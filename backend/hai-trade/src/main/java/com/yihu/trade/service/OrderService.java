package com.yihu.trade.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yihu.common.BizException;
import com.yihu.common.PageResult;
import com.yihu.common.R;
import com.yihu.trade.client.AuthClient;
import com.yihu.trade.client.CareClient;
import com.yihu.trade.client.CatalogClient;
import com.yihu.trade.dto.TradeDtos.*;
import com.yihu.trade.entity.*;
import com.yihu.trade.mapper.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

import static com.yihu.trade.service.RemoteSupport.data;

@Service
public class OrderService {
    private static final Set<String> TYPES = Set.of("SERVICE", "PRODUCT", "PACKAGE");
    private static final Set<String> PAY_METHODS = Set.of("WECHAT", "ALIPAY");
    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final OrderLogMapper orderLogMapper;
    private final CartItemMapper cartItemMapper;
    private final ReviewMapper reviewMapper;
    private final PaymentRecordMapper paymentRecordMapper;
    private final AuthClient authClient;
    private final CatalogClient catalogClient;
    private final CareClient careClient;
    private final TradeRedisService tradeRedisService;
    private final TransactionTemplate transactionTemplate;
    private final long unpaidTimeoutSeconds;

    public OrderService(OrderMapper orderMapper, OrderItemMapper orderItemMapper, OrderLogMapper orderLogMapper,
                        CartItemMapper cartItemMapper, ReviewMapper reviewMapper, PaymentRecordMapper paymentRecordMapper,
                        AuthClient authClient, CatalogClient catalogClient, CareClient careClient,
                        TradeRedisService tradeRedisService, TransactionTemplate transactionTemplate,
                        @Value("${app.order.unpaid-timeout-seconds:3600}") long unpaidTimeoutSeconds) {
        this.orderMapper = orderMapper;
        this.orderItemMapper = orderItemMapper;
        this.orderLogMapper = orderLogMapper;
        this.cartItemMapper = cartItemMapper;
        this.reviewMapper = reviewMapper;
        this.paymentRecordMapper = paymentRecordMapper;
        this.authClient = authClient;
        this.catalogClient = catalogClient;
        this.careClient = careClient;
        this.tradeRedisService = tradeRedisService;
        this.transactionTemplate = transactionTemplate;
        this.unpaidTimeoutSeconds = Math.max(5L, unpaidTimeoutSeconds);
    }

    // ------------------------- 下单与支付 -------------------------

    public OrderView create(Long userId, CreateOrderRequest request, String idempotencyKey) {
        String key = normalizeIdempotencyKey(idempotencyKey);
        if (key == null) {
            return createOrderInTransaction(userId, request, null);
        }
        OrderView existing = findExistingOrder(userId, key);
        if (existing != null) {
            return existing;
        }
        Boolean lock = tradeRedisService.tryLockIdempotency(userId, key);
        if (Boolean.FALSE.equals(lock)) {
            // 同一幂等键的请求正在处理：短暂等待首个请求提交，通常可以直接拿到同一笔订单
            for (int i = 0; i < 25; i++) {
                sleepQuietly(120L);
                existing = findExistingOrder(userId, key);
                if (existing != null) {
                    return existing;
                }
            }
            throw new BizException(409, "订单正在处理中，请稍后在“我的订单”查看");
        }
        boolean lockAcquired = Boolean.TRUE.equals(lock);
        try {
            existing = findExistingOrder(userId, key);
            if (existing != null) {
                if (lockAcquired) {
                    tradeRedisService.releaseIdempotency(userId, key);
                }
                return existing;
            }
            // 成功时保留幂等占位直到 TTL 到期：期间并发的重复请求会等待并返回刚才创建的订单
            // 注意：事务只包住真正的写库过程，等待与查询在事务外进行，保证 READ_COMMITTED 下能看到前一个请求的提交
            return createOrderInTransaction(userId, request, key);
        } catch (RuntimeException ex) {
            if (lockAcquired) {
                tradeRedisService.releaseIdempotency(userId, key);
            }
            throw ex;
        }
    }

    private OrderView createOrderInTransaction(Long userId, CreateOrderRequest request, String idempotencyKey) {
        OrderView result = transactionTemplate.execute(status -> createOrder(userId, request, idempotencyKey));
        if (result == null) {
            throw new BizException(500, "订单创建失败，请稍后重试");
        }
        return result;
    }

    private OrderView createOrder(Long userId, CreateOrderRequest request, String idempotencyKey) {
        if (request.addressId() == null) {
            throw new BizException(400, "请选择服务地址");
        }
        Map<String, Object> user = data(authClient.user(userId));
        String userName = Objects.toString(user.get("nickname"), "颐护用户");
        AddressSnapshot address = data(authClient.address(request.addressId(), userId));
        if (address == null) {
            throw new BizException(404, "服务地址不存在");
        }

        List<CheckoutLine> sourceLines = new ArrayList<>();
        List<Long> selectedCartIds = new ArrayList<>();
        if (request.directItem() != null) {
            DirectItem direct = request.directItem();
            int quantity = direct.quantity() == null ? 1 : direct.quantity();
            if (direct.itemId() == null || quantity < 1 || quantity > 99) {
                throw new BizException(400, "下单项目或数量不正确");
            }
            sourceLines.add(new CheckoutLine(normalizeType(direct.itemType()), direct.itemId(), quantity));
        } else {
            if (request.cartItemIds() == null || request.cartItemIds().isEmpty()) {
                throw new BizException(400, "请选择要结算的项目");
            }
            selectedCartIds = request.cartItemIds().stream().filter(Objects::nonNull).distinct().toList();
            List<CartItem> cartRows = cartItemMapper.selectBatchIds(selectedCartIds);
            if (cartRows.size() != selectedCartIds.size() || cartRows.stream().anyMatch(c -> !userId.equals(c.getUserId()))) {
                throw new BizException(400, "购物车中有无效项目，请刷新后重试");
            }
            for (CartItem cart : cartRows) {
                sourceLines.add(new CheckoutLine(normalizeType(cart.getItemType()), cart.getItemId(), cart.getQuantity()));
            }
        }

        // 合并同项目，防止重复行绕过库存校验
        Map<String, CheckoutLine> merged = new LinkedHashMap<>();
        for (CheckoutLine line : sourceLines) {
            String key = line.type() + ":" + line.id();
            CheckoutLine old = merged.get(key);
            int quantity = line.quantity() + (old == null ? 0 : old.quantity());
            if (quantity > 99) {
                throw new BizException(400, "同一项目最多预约 99 件");
            }
            merged.put(key, new CheckoutLine(line.type(), line.id(), quantity));
        }

        List<ResolvedLine> resolvedLines = new ArrayList<>();
        List<ReserveLine> reserveLines = new ArrayList<>();
        BigDecimal itemsAmount = BigDecimal.ZERO;
        boolean hasService = false;
        for (CheckoutLine line : merged.values()) {
            CatalogItemView info = data(catalogClient.resolve(new ResolveRequest(line.type(), line.id())));
            if (info.status() == null || info.status() != 1) {
                throw new BizException(409, "「" + info.name() + "」已下架，请移除后重试");
            }
            if ("PRODUCT".equals(line.type()) && (info.stock() == null || info.stock() < line.quantity())) {
                throw new BizException(409, "「" + info.name() + "」库存不足，当前仅剩 " + (info.stock() == null ? 0 : info.stock()) + " 件");
            }
            if (!"PRODUCT".equals(line.type())) {
                hasService = true;
            }
            resolvedLines.add(new ResolvedLine(info, line.type(), line.quantity()));
            reserveLines.add(new ReserveLine(line.type(), line.id(), line.quantity()));
            itemsAmount = itemsAmount.add(info.price().multiply(BigDecimal.valueOf(line.quantity())));
        }
        itemsAmount = itemsAmount.setScale(2, RoundingMode.HALF_UP);

        LocalDate appointmentDate = null;
        String appointmentTime = null;
        if (hasService) {
            if (request.appointmentDate() == null) {
                throw new BizException(400, "请选择上门服务日期");
            }
            if (request.appointmentDate().isBefore(LocalDate.now())) {
                throw new BizException(400, "预约日期不能早于今天");
            }
            if (!StringUtils.hasText(request.appointmentTime())) {
                throw new BizException(400, "请选择上门服务时段");
            }
            appointmentDate = request.appointmentDate();
            appointmentTime = request.appointmentTime().trim();
            if (appointmentTime.length() > 50) {
                throw new BizException(400, "预约时段格式不正确");
            }
        }

        String patientName = userName;
        String healthSnapshot = null;
        if (request.familyMemberId() != null) {
            FamilySnapshot family = data(authClient.family(request.familyMemberId(), userId));
            patientName = family.name();
            healthSnapshot = "姓名：" + family.name() + "｜关系：" + family.relation() + "｜性别：" + family.gender()
                    + "｜年龄：" + family.age() + "岁｜过敏史：" + family.allergies() + "｜既往病史：" + family.medicalHistory()
                    + "｜行动能力：" + family.mobility() + "｜照护备注：" + family.careNotes();
        }

        boolean hasProduct = resolvedLines.stream().anyMatch(l -> "PRODUCT".equals(l.type()));
        String orderType = hasProduct && hasService ? "MIXED" : (hasService ? "SERVICE" : "PRODUCT");
        String addressText = address.region() + " " + address.detail();
        LocalDateTime now = LocalDateTime.now();
        BigDecimal discount = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        BigDecimal payable = itemsAmount.subtract(discount).setScale(2, RoundingMode.HALF_UP);

        data(catalogClient.reserve(reserveLines));
        try {
            CareOrder order = new CareOrder();
            order.setOrderNo(generateOrderNo(now));
            order.setIdempotencyKey(idempotencyKey);
            order.setUserId(userId);
            order.setUserName(userName);
            order.setOrderType(orderType);
            order.setStatus("PENDING_PAYMENT");
            order.setAddressId(address.id());
            order.setAddressText(addressText);
            order.setContactName(address.contactName());
            order.setContactPhone(address.contactPhone());
            order.setAppointmentDate(appointmentDate);
            order.setAppointmentTime(appointmentTime);
            order.setFamilyMemberId(request.familyMemberId());
            order.setPatientName(patientName);
            order.setHealthSnapshot(healthSnapshot);
            order.setServiceNote(StringUtils.hasText(request.serviceNote()) ? request.serviceNote().trim() : null);
            order.setItemsAmount(itemsAmount);
            order.setDiscountAmount(discount);
            order.setPayableAmount(payable);
            order.setReviewed(0);
            order.setCreatedAt(now);
            order.setUpdatedAt(now);
            orderMapper.insert(order);

            List<OrderItem> items = new ArrayList<>();
            for (ResolvedLine line : resolvedLines) {
                CatalogItemView info = line.info();
                OrderItem item = new OrderItem();
                item.setOrderId(order.getId());
                item.setItemType(line.type());
                item.setItemId(info.id());
                item.setName(info.name());
                item.setSubtitle(info.subtitle());
                item.setUnit(info.unit());
                item.setCoverKey(info.coverKey());
                item.setPrice(info.price());
                item.setQuantity(line.quantity());
                item.setSubtotal(info.price().multiply(BigDecimal.valueOf(line.quantity())).setScale(2, RoundingMode.HALF_UP));
                item.setDuration(info.duration());
                item.setCategoryId(info.categoryId());
                item.setCategoryName(info.categoryName());
                orderItemMapper.insert(item);
                items.add(item);
            }
            addLog(order.getId(), "CREATE", "订单已提交", hasService ? "已为您保留服务档期，请尽快完成支付" : "已为您锁定商品库存，请尽快完成支付", userName);
            if (!selectedCartIds.isEmpty()) {
                cartItemMapper.deleteBatchIds(selectedCartIds);
            }
            long paymentDeadlineMillis = now.plusSeconds(unpaidTimeoutSeconds)
                    .atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
            tradeRedisService.enqueueUnpaid(order.getId(), paymentDeadlineMillis);
            List<OrderLog> logs = orderLogMapper.selectList(new LambdaQueryWrapper<OrderLog>()
                    .eq(OrderLog::getOrderId, order.getId()).orderByAsc(OrderLog::getId));
            return new OrderView(order, items, logs, null);
        } catch (RuntimeException ex) {
            try {
                catalogClient.release(reserveLines);
            } catch (Exception ignored) {
                // 保留原始业务异常
            }
            throw ex;
        }
    }

    @Transactional
    public OrderView pay(Long userId, Long orderId, String method) {
        CareOrder order = requireOwn(userId, orderId);
        if (!"PENDING_PAYMENT".equals(order.getStatus())) {
            throw new BizException(400, "当前订单不能支付，请刷新后查看最新状态");
        }
        String payMethod = method == null ? "" : method.trim().toUpperCase();
        if (!PAY_METHODS.contains(payMethod)) {
            throw new BizException(400, "请选择微信支付或支付宝");
        }
        LocalDateTime now = LocalDateTime.now();
        int updated = orderMapper.update(null, new LambdaUpdateWrapper<CareOrder>()
                .eq(CareOrder::getId, orderId)
                .eq(CareOrder::getStatus, "PENDING_PAYMENT")
                .set(CareOrder::getStatus, "PAID")
                .set(CareOrder::getPaidMethod, payMethod)
                .set(CareOrder::getPaidAt, now)
                .set(CareOrder::getUpdatedAt, now));
        if (updated == 0) {
            throw new BizException(409, "订单状态已变化，请刷新后重试");
        }

        PaymentRecord record = new PaymentRecord();
        record.setOrderId(orderId);
        record.setPaymentNo("PAY" + now.format(DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS")) + String.format("%02d", ThreadLocalRandom.current().nextInt(100)));
        record.setAmount(order.getPayableAmount());
        record.setMethod(payMethod);
        record.setStatus("SUCCESS");
        record.setCreatedAt(now);
        paymentRecordMapper.insert(record);
        addLog(orderId, "PAY", "支付成功", payMethodName(payMethod) + "已支付 ¥" + order.getPayableAmount() + "，等待平台安排服务人员", order.getUserName());
        tradeRedisService.removeUnpaid(orderId);
        return detailInternal(orderId);
    }

    @Transactional
    public OrderView cancel(Long userId, Long orderId, String reason) {
        CareOrder order = requireOwn(userId, orderId);
        if (!"PENDING_PAYMENT".equals(order.getStatus())) {
            throw new BizException(400, "仅待支付订单可直接取消，已支付订单请申请退款");
        }
        LocalDateTime now = LocalDateTime.now();
        String cancelReason = StringUtils.hasText(reason) ? reason.trim() : "用户取消订单";
        int updated = orderMapper.update(null, new LambdaUpdateWrapper<CareOrder>()
                .eq(CareOrder::getId, orderId)
                .eq(CareOrder::getStatus, "PENDING_PAYMENT")
                .set(CareOrder::getStatus, "CANCELLED")
                .set(CareOrder::getCancelReason, cancelReason)
                .set(CareOrder::getCancelledAt, now)
                .set(CareOrder::getUpdatedAt, now));
        if (updated == 0) {
            throw new BizException(409, "订单状态已变化，请刷新后重试");
        }
        data(catalogClient.release(reserveLines(orderId)));
        addLog(orderId, "CANCEL", "订单已取消", cancelReason, order.getUserName());
        tradeRedisService.removeUnpaid(orderId);
        return detailInternal(orderId);
    }

    /**
     * 系统取消超过支付时限的未支付订单，释放已预占的库存 / 服务名额。
     * 使用条件更新抢占状态，避免与用户同时支付产生冲突。
     */
    @Transactional
    public boolean cancelExpiredOrder(Long orderId) {
        CareOrder order = orderId == null ? null : orderMapper.selectById(orderId);
        if (order == null || !"PENDING_PAYMENT".equals(order.getStatus())) {
            return false;
        }
        LocalDateTime now = LocalDateTime.now();
        if (order.getCreatedAt() != null && order.getCreatedAt().plusSeconds(unpaidTimeoutSeconds).isAfter(now)) {
            return false;
        }
        String detail = "超过支付时限未支付，系统已释放库存或服务名额";
        int updated = orderMapper.update(null, new LambdaUpdateWrapper<CareOrder>()
                .eq(CareOrder::getId, orderId)
                .eq(CareOrder::getStatus, "PENDING_PAYMENT")
                .set(CareOrder::getStatus, "CANCELLED")
                .set(CareOrder::getCancelReason, "超时未支付，系统已自动取消订单")
                .set(CareOrder::getCancelledAt, now)
                .set(CareOrder::getUpdatedAt, now));
        if (updated == 0) {
            return false;
        }
        data(catalogClient.release(reserveLines(orderId)));
        addLog(orderId, "CANCEL", "订单已自动取消", detail, "系统");
        tradeRedisService.removeUnpaid(orderId);
        return true;
    }

    @Transactional
    public OrderView requestRefund(Long userId, Long orderId, String reason) {
        CareOrder order = requireOwn(userId, orderId);
        if (!Set.of("PAID", "ASSIGNED").contains(order.getStatus())) {
            throw new BizException(400, "服务已开始或订单已完成，当前无法在线申请退款");
        }
        if (!StringUtils.hasText(reason)) {
            throw new BizException(400, "请填写退款原因");
        }
        LocalDateTime now = LocalDateTime.now();
        order.setRefundPrevStatus(order.getStatus());
        order.setStatus("REFUNDING");
        order.setRefundReason(reason.trim());
        order.setRefundRequestedAt(now);
        order.setUpdatedAt(now);
        orderMapper.updateById(order);
        addLog(orderId, "REFUND_REQUEST", "已申请退款", "退款原因：" + reason.trim() + "，平台将在 1 个工作日内处理", order.getUserName());
        return detailInternal(orderId);
    }

    @Transactional
    public OrderView confirmComplete(Long userId, Long orderId) {
        CareOrder order = requireOwn(userId, orderId);
        if (!"IN_SERVICE".equals(order.getStatus())) {
            throw new BizException(400, "当前订单不在服务中，无法确认完成");
        }
        markCompleted(order, "用户确认服务完成", order.getUserName());
        try {
            careClient.changeAssignmentStatus(orderId, new AssignmentStatusRequest("COMPLETED"));
        } catch (Exception ignored) {
            // 订单状态已确认，服务记录同步失败不影响主流程
        }
        return detailInternal(orderId);
    }

    @Transactional
    public Review submitReview(Long userId, Long orderId, ReviewRequest request) {
        CareOrder order = requireOwn(userId, orderId);
        if (!"COMPLETED".equals(order.getStatus())) {
            throw new BizException(400, "完成服务后才能评价");
        }
        if (order.getReviewed() != null && order.getReviewed() == 1) {
            throw new BizException(409, "该订单已经评价过了");
        }
        List<OrderItem> items = items(orderId);
        if (items.isEmpty()) {
            throw new BizException(400, "订单没有可评价的项目");
        }
        OrderItem primary = items.stream().filter(i -> !"PRODUCT".equals(i.getItemType())).findFirst().orElse(items.get(0));
        LocalDateTime now = LocalDateTime.now();
        Review review = new Review();
        review.setOrderId(orderId);
        review.setUserId(userId);
        review.setUserName(order.getUserName());
        review.setItemType(primary.getItemType());
        review.setItemId(primary.getItemId());
        review.setItemName(primary.getName());
        review.setRating(request.rating());
        review.setContent(request.content().trim());
        review.setTags(StringUtils.hasText(request.tags()) ? request.tags().trim() : "");
        review.setStatus(1);
        review.setCreatedAt(now);
        review.setUpdatedAt(now);
        reviewMapper.insert(review);
        order.setReviewed(1);
        order.setUpdatedAt(now);
        orderMapper.updateById(order);
        addLog(orderId, "REVIEW", "已发表评价", "感谢您的真实反馈，我们已收到您的 " + request.rating() + " 星评价", order.getUserName());
        return review;
    }

    // ------------------------- 查询 -------------------------

    public List<OrderView> listMine(Long userId, String statusParam) {
        LambdaQueryWrapper<CareOrder> wrapper = new LambdaQueryWrapper<CareOrder>().eq(CareOrder::getUserId, userId);
        List<String> statuses = parseStatuses(statusParam);
        if (!statuses.isEmpty()) {
            wrapper.in(CareOrder::getStatus, statuses);
        }
        wrapper.orderByDesc(CareOrder::getCreatedAt).orderByDesc(CareOrder::getId);
        return orderMapper.selectList(wrapper).stream().map(this::toSummary).toList();
    }

    public OrderView detailForUser(Long userId, Long orderId) {
        requireOwn(userId, orderId);
        return detailInternal(orderId);
    }

    public OrderView detailForAdmin(Long orderId) {
        requireOrder(orderId);
        return detailInternal(orderId);
    }

    public PageResult<OrderView> adminList(String keyword, String statusParam, long page, long size) {
        LambdaQueryWrapper<CareOrder> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            String kw = keyword.trim();
            wrapper.and(q -> q.like(CareOrder::getOrderNo, kw).or().like(CareOrder::getContactName, kw)
                    .or().like(CareOrder::getContactPhone, kw).or().like(CareOrder::getUserName, kw)
                    .or().like(CareOrder::getPatientName, kw));
        }
        List<String> statuses = parseStatuses(statusParam);
        if (!statuses.isEmpty()) {
            wrapper.in(CareOrder::getStatus, statuses);
        }
        wrapper.orderByDesc(CareOrder::getCreatedAt).orderByDesc(CareOrder::getId);
        Page<CareOrder> result = orderMapper.selectPage(new Page<>(page, Math.max(1, Math.min(size, 100))), wrapper);
        List<OrderView> records = result.getRecords().stream().map(this::toSummary).toList();
        return new PageResult<>(records, result.getTotal(), result.getCurrent(), result.getSize());
    }

    // ------------------------- 后台派单与售后 -------------------------

    @Transactional
    public OrderView dispatch(Long orderId, DispatchRequest request) {
        CareOrder order = requireOrder(orderId);
        if (!Set.of("PAID", "ASSIGNED").contains(order.getStatus())) {
            throw new BizException(409, "当前订单状态不可派单，请刷新后重试");
        }
        List<OrderItem> items = items(orderId);
        String summary = items.stream().map(i -> i.getName() + " ×" + i.getQuantity()).collect(Collectors.joining("、"));
        AssignRequest assignRequest = new AssignRequest(orderId, request.caregiverId(), order.getOrderNo(), order.getUserId(),
                order.getUserName(), order.getAddressText(), order.getContactName(), order.getContactPhone(), order.getPatientName(),
                order.getHealthSnapshot(), order.getServiceNote(), summary, order.getAppointmentDate(), order.getAppointmentTime());
        CareAssignmentView assignment = data(careClient.assign(assignRequest));
        boolean reassign = "ASSIGNED".equals(order.getStatus()) && order.getCaregiverId() != null;
        order.setCaregiverId(assignment.caregiverId());
        order.setCaregiverName(assignment.caregiverName());
        order.setStatus("ASSIGNED");
        order.setUpdatedAt(LocalDateTime.now());
        orderMapper.updateById(order);
        addLog(orderId, reassign ? "REASSIGN" : "DISPATCH", reassign ? "服务人员已改派" : "已为您安排服务人员",
                "服务人员：" + assignment.caregiverName() + "。服务开始前可继续沟通具体上门时间", order.getUserName());
        return detailInternal(orderId);
    }

    @Transactional
    public OrderView approveRefund(Long orderId, String remark) {
        CareOrder order = requireOrder(orderId);
        if (!"REFUNDING".equals(order.getStatus())) {
            throw new BizException(409, "该订单当前没有待处理的退款申请");
        }
        data(catalogClient.release(reserveLines(orderId)));
        LocalDateTime now = LocalDateTime.now();
        order.setStatus("REFUNDED");
        order.setRefundRemark(StringUtils.hasText(remark) ? remark.trim() : "平台审核通过，退款将原路退回");
        order.setRefundedAt(now);
        order.setUpdatedAt(now);
        orderMapper.updateById(order);
        try {
            careClient.changeAssignmentStatus(orderId, new AssignmentStatusRequest("CANCELLED"));
        } catch (Exception ignored) {
            // 退款主流程不受影响
        }
        addLog(orderId, "REFUND_APPROVE", "退款审核通过", order.getRefundRemark() + "，退款金额 ¥" + order.getPayableAmount(), "平台管理员");
        return detailInternal(orderId);
    }

    @Transactional
    public OrderView rejectRefund(Long orderId, String remark) {
        CareOrder order = requireOrder(orderId);
        if (!"REFUNDING".equals(order.getStatus())) {
            throw new BizException(409, "该订单当前没有待处理的退款申请");
        }
        String previous = StringUtils.hasText(order.getRefundPrevStatus()) ? order.getRefundPrevStatus()
                : (order.getCaregiverId() != null ? "ASSIGNED" : "PAID");
        order.setStatus(previous);
        order.setRefundRemark(StringUtils.hasText(remark) ? remark.trim() : "经核实暂不符合退款条件，服务将按原计划进行");
        order.setUpdatedAt(LocalDateTime.now());
        orderMapper.updateById(order);
        addLog(orderId, "REFUND_REJECT", "退款申请未通过", order.getRefundRemark(), "平台管理员");
        return detailInternal(orderId);
    }

    @Transactional
    public void changeStatusByStaff(Long orderId, ChangeStatusRequest request) {
        CareOrder order = requireOrder(orderId);
        String target = request.status() == null ? "" : request.status().trim().toUpperCase();
        String operator = StringUtils.hasText(request.operator()) ? request.operator().trim() : "服务人员";
        String detail = StringUtils.hasText(request.detail()) ? request.detail().trim() : "服务人员更新了订单进度";
        if ("IN_SERVICE".equals(target)) {
            if (!"ASSIGNED".equals(order.getStatus())) {
                throw new BizException(409, "订单当前状态无法开始服务，请刷新后重试");
            }
            order.setStatus("IN_SERVICE");
            order.setUpdatedAt(LocalDateTime.now());
            orderMapper.updateById(order);
            addLog(orderId, "START", "服务已开始", detail, operator);
        } else if ("COMPLETED".equals(target)) {
            if (!"IN_SERVICE".equals(order.getStatus())) {
                throw new BizException(409, "请先开始服务，再提交完成记录");
            }
            markCompleted(order, detail, operator);
        } else {
            throw new BizException(400, "不支持的目标状态");
        }
    }

    private String normalizeIdempotencyKey(String idempotencyKey) {
        if (!StringUtils.hasText(idempotencyKey)) {
            return null;
        }
        String key = idempotencyKey.trim();
        if (key.length() < 8 || key.length() > 80 || !key.matches("^[A-Za-z0-9._:-]+$")) {
            throw new BizException(400, "幂等键格式不正确");
        }
        return key;
    }

    private OrderView findExistingOrder(Long userId, String key) {
        CareOrder existing = orderMapper.selectOne(new LambdaQueryWrapper<CareOrder>()
                .eq(CareOrder::getUserId, userId)
                .eq(CareOrder::getIdempotencyKey, key)
                .last("LIMIT 1"));
        return existing == null ? null : detailInternal(existing.getId());
    }

    private void sleepQuietly(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new BizException(409, "订单正在处理中，请稍后重试");
        }
    }

    public CareOrder requireOrder(Long orderId) {
        CareOrder order = orderId == null ? null : orderMapper.selectById(orderId);
        if (order == null) {
            throw new BizException(404, "订单不存在");
        }
        return order;
    }

    private CareOrder requireOwn(Long userId, Long orderId) {
        CareOrder order = requireOrder(orderId);
        if (!order.getUserId().equals(userId)) {
            throw new BizException(403, "无权查看或操作该订单");
        }
        return order;
    }

    private OrderView detailInternal(Long orderId) {
        CareOrder order = requireOrder(orderId);
        List<OrderItem> items = items(orderId);
        List<OrderLog> logs = orderLogMapper.selectList(new LambdaQueryWrapper<OrderLog>()
                .eq(OrderLog::getOrderId, orderId).orderByAsc(OrderLog::getCreatedAt).orderByAsc(OrderLog::getId));
        AssignmentDetailView assignment = null;
        try {
            R<AssignmentDetailView> response = careClient.assignment(orderId);
            if (response != null && response.getCode() == 200 && response.getData() != null) {
                assignment = response.getData();
            }
        } catch (Exception ignored) {
            // 服务履约信息暂不可用时不阻断订单详情
        }
        return new OrderView(order, items, logs, assignment);
    }

    private OrderView toSummary(CareOrder order) {
        return new OrderView(order, items(order.getId()), null, null);
    }

    private List<OrderItem> items(Long orderId) {
        return orderItemMapper.selectList(new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, orderId).orderByAsc(OrderItem::getId));
    }

    private List<ReserveLine> reserveLines(Long orderId) {
        return items(orderId).stream().map(i -> new ReserveLine(i.getItemType(), i.getItemId(), i.getQuantity())).toList();
    }

    private void markCompleted(CareOrder order, String detail, String operator) {
        LocalDateTime now = LocalDateTime.now();
        order.setStatus("COMPLETED");
        order.setCompletedAt(now);
        order.setUpdatedAt(now);
        orderMapper.updateById(order);
        addLog(order.getId(), "COMPLETE", "服务已完成", detail, operator);
    }

    private void addLog(Long orderId, String action, String title, String detail, String operator) {
        OrderLog log = new OrderLog();
        log.setOrderId(orderId);
        log.setAction(action);
        log.setTitle(title);
        log.setDetail(detail);
        log.setOperator(operator);
        log.setCreatedAt(LocalDateTime.now());
        orderLogMapper.insert(log);
    }

    private String normalizeType(String type) {
        String normalized = type == null ? "" : type.trim().toUpperCase();
        if (!TYPES.contains(normalized)) {
            throw new BizException(400, "不支持的项目类型");
        }
        return normalized;
    }

    private List<String> parseStatuses(String statusParam) {
        if (!StringUtils.hasText(statusParam)) {
            return List.of();
        }
        return Arrays.stream(statusParam.split(",")).map(String::trim).filter(StringUtils::hasText)
                .map(String::toUpperCase).distinct().toList();
    }

    private String payMethodName(String method) {
        return "WECHAT".equals(method) ? "微信支付" : "支付宝";
    }

    private String generateOrderNo(LocalDateTime now) {
        return "YH" + now.format(DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS"))
                + String.format("%02d", ThreadLocalRandom.current().nextInt(100));
    }

    private record CheckoutLine(String type, Long id, int quantity) {
    }

    private record ResolvedLine(CatalogItemView info, String type, int quantity) {
    }
}
