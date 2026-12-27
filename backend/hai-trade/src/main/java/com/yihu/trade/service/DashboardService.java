package com.yihu.trade.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yihu.trade.client.AuthClient;
import com.yihu.trade.client.CareClient;
import com.yihu.trade.client.CatalogClient;
import com.yihu.trade.dto.*;
import com.yihu.trade.dto.TradeDtos.*;
import com.yihu.trade.entity.CareOrder;
import com.yihu.trade.entity.OrderItem;
import com.yihu.trade.mapper.OrderItemMapper;
import com.yihu.trade.mapper.OrderMapper;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.yihu.trade.service.RemoteSupport.data;

@Service
public class DashboardService {
    private static final List<String> REVENUE_STATUSES = List.of("PAID", "ASSIGNED", "IN_SERVICE", "COMPLETED");
    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final AuthClient authClient;
    private final CatalogClient catalogClient;
    private final CareClient careClient;

    public DashboardService(OrderMapper orderMapper, OrderItemMapper orderItemMapper, AuthClient authClient,
                            CatalogClient catalogClient, CareClient careClient) {
        this.orderMapper = orderMapper;
        this.orderItemMapper = orderItemMapper;
        this.authClient = authClient;
        this.catalogClient = catalogClient;
        this.careClient = careClient;
    }

    public DashboardView dashboard() {
        LocalDate today = LocalDate.now();
        LocalDateTime todayStart = today.atStartOfDay();

        long totalOrders = orderMapper.selectCount(null);
        long todayOrders = orderMapper.selectCount(new LambdaQueryWrapper<CareOrder>().ge(CareOrder::getCreatedAt, todayStart));
        long pendingDispatch = countByStatus("PAID");
        long pendingRefund = countByStatus("REFUNDING");
        long inService = countByStatus("IN_SERVICE");
        long completedOrders = countByStatus("COMPLETED");
        long todayAppointments = orderMapper.selectCount(new LambdaQueryWrapper<CareOrder>()
                .eq(CareOrder::getAppointmentDate, today).in(CareOrder::getStatus, List.of("ASSIGNED", "IN_SERVICE", "COMPLETED")));
        BigDecimal totalRevenue = money(orderMapper.sumValidRevenue());
        BigDecimal todayRevenue = money(orderMapper.sumRevenueSince(todayStart));

        Map<String, Object> authStats = data(authClient.stats());
        long customerCount = number(authStats.get("customerCount"));
        long newCustomers = number(authStats.get("newCustomersThisMonth"));
        Map<String, Object> catalogStats = data(catalogClient.overview());
        long lowStockCount = number(catalogStats.get("lowStockCount"));
        double completionRate = totalOrders == 0 ? 0 : Math.round(completedOrders * 1000.0 / totalOrders) / 10.0;

        DashboardSummary summary = new DashboardSummary(totalOrders, todayOrders, totalRevenue, todayRevenue,
                customerCount, newCustomers, pendingDispatch, pendingRefund, inService, todayAppointments,
                lowStockCount, completedOrders, completionRate);

        List<TrendPoint> trend = buildTrend(today);
        List<CategoryPoint> categories = orderMapper.categorySales().stream()
                .map(c -> new CategoryPoint(c.getName(), money(c.getAmount()), c.getOrders() == null ? 0 : c.getOrders())).toList();
        List<StaffPoint> staff = buildStaff();
        List<StatusPoint> statuses = orderMapper.statusCounts().stream()
                .map(s -> new StatusPoint(s.getStatus(), s.getTotal() == null ? 0 : s.getTotal())).toList();
        List<ProductSnapshot> lowStock = data(catalogClient.lowStock(10));
        List<OrderView> recentOrders = orderMapper.selectList(new LambdaQueryWrapper<CareOrder>()
                        .orderByDesc(CareOrder::getCreatedAt).last("LIMIT 5")).stream()
                .map(o -> new OrderView(o, orderItemMapper.selectList(new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, o.getId())), null, null))
                .toList();

        return new DashboardView(summary, trend, categories, staff, statuses, lowStock, recentOrders);
    }

    private List<TrendPoint> buildTrend(LocalDate today) {
        LocalDate start = today.minusDays(13);
        List<DailyMetric> rows = orderMapper.dailyRevenue(start.atStartOfDay());
        Map<LocalDate, DailyMetric> byDay = rows.stream().filter(r -> r.getDay() != null)
                .collect(Collectors.toMap(DailyMetric::getDay, Function.identity(), (a, b) -> a));
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM-dd");
        List<TrendPoint> points = new ArrayList<>();
        for (int i = 0; i < 14; i++) {
            LocalDate day = start.plusDays(i);
            DailyMetric metric = byDay.get(day);
            points.add(new TrendPoint(day.format(formatter), metric == null ? BigDecimal.ZERO.setScale(2) : money(metric.getAmount()),
                    metric == null || metric.getOrders() == null ? 0 : metric.getOrders()));
        }
        return points;
    }

    private List<StaffPoint> buildStaff() {
        List<CaregiverView> caregivers = data(careClient.caregivers());
        Map<Long, StaffMetric> metrics = orderMapper.staffPerformance().stream()
                .collect(Collectors.toMap(StaffMetric::getCaregiverId, Function.identity(), (a, b) -> a));
        return caregivers.stream()
                .filter(c -> c.status() != null && c.status() == 1)
                .map(c -> {
                    StaffMetric m = metrics.get(c.id());
                    return new StaffPoint(c.id(), c.name(), c.title(), c.avatarColor(),
                            m == null || m.getCompleted() == null ? 0 : m.getCompleted(),
                            m == null ? BigDecimal.ZERO.setScale(2) : money(m.getRevenue()), c.rating(), c.status());
                })
                .sorted(Comparator.comparingLong(StaffPoint::completedOrders).reversed()
                        .thenComparing((a, b) -> b.rating().compareTo(a.rating())))
                .limit(5)
                .toList();
    }

    private long countByStatus(String status) {
        return orderMapper.selectCount(new LambdaQueryWrapper<CareOrder>().eq(CareOrder::getStatus, status));
    }

    private long number(Object value) {
        if (value instanceof Number n) {
            return n.longValue();
        }
        try {
            return value == null ? 0 : Long.parseLong(String.valueOf(value));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private BigDecimal money(BigDecimal value) {
        return (value == null ? BigDecimal.ZERO : value).setScale(2, RoundingMode.HALF_UP);
    }
}
