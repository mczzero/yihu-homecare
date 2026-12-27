package com.yihu.trade.controller;

import com.yihu.common.R;
import com.yihu.trade.dto.TradeDtos.*;
import com.yihu.trade.entity.Review;
import com.yihu.trade.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/trade/orders")
public class OrderController {
    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public R<OrderView> create(@RequestHeader("X-User-Id") Long userId,
                               @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
                               @Valid @RequestBody CreateOrderRequest request) {
        return R.ok("订单已提交", orderService.create(userId, request, idempotencyKey));
    }

    @GetMapping
    public R<List<OrderView>> list(@RequestHeader("X-User-Id") Long userId,
                                   @RequestParam(required = false) String status) {
        return R.ok(orderService.listMine(userId, status));
    }

    @GetMapping("/{id}")
    public R<OrderView> detail(@RequestHeader("X-User-Id") Long userId, @PathVariable Long id) {
        return R.ok(orderService.detailForUser(userId, id));
    }

    @PostMapping("/{id}/pay")
    public R<OrderView> pay(@RequestHeader("X-User-Id") Long userId, @PathVariable Long id,
                            @Valid @RequestBody PayRequest request) {
        return R.ok("支付成功", orderService.pay(userId, id, request.method()));
    }

    @PostMapping("/{id}/cancel")
    public R<OrderView> cancel(@RequestHeader("X-User-Id") Long userId, @PathVariable Long id,
                               @RequestBody(required = false) CancelRequest request) {
        return R.ok("订单已取消", orderService.cancel(userId, id, request == null ? null : request.reason()));
    }

    @PostMapping("/{id}/refund")
    public R<OrderView> refund(@RequestHeader("X-User-Id") Long userId, @PathVariable Long id,
                               @Valid @RequestBody RefundRequest request) {
        return R.ok("退款申请已提交", orderService.requestRefund(userId, id, request.reason()));
    }

    @PostMapping("/{id}/confirm")
    public R<OrderView> confirm(@RequestHeader("X-User-Id") Long userId, @PathVariable Long id) {
        return R.ok("已确认服务完成", orderService.confirmComplete(userId, id));
    }

    @PostMapping("/{id}/review")
    public R<Review> review(@RequestHeader("X-User-Id") Long userId, @PathVariable Long id,
                            @Valid @RequestBody ReviewRequest request) {
        return R.ok("评价已发布，感谢您的反馈", orderService.submitReview(userId, id, request));
    }
}
