package com.yihu.trade.controller;

import com.yihu.common.PageResult;
import com.yihu.common.R;
import com.yihu.trade.dto.TradeDtos.*;
import com.yihu.trade.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/trade/admin/orders")
public class AdminOrderController {
    private final OrderService orderService;

    public AdminOrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping
    public R<PageResult<OrderView>> list(@RequestParam(required = false) String keyword,
                                         @RequestParam(required = false) String status,
                                         @RequestParam(defaultValue = "1") long page,
                                         @RequestParam(defaultValue = "10") long size) {
        return R.ok(orderService.adminList(keyword, status, page, size));
    }

    @GetMapping("/{id}")
    public R<OrderView> detail(@PathVariable Long id) {
        return R.ok(orderService.detailForAdmin(id));
    }

    @PostMapping("/{id}/dispatch")
    public R<OrderView> dispatch(@PathVariable Long id, @Valid @RequestBody DispatchRequest request) {
        return R.ok("派单成功", orderService.dispatch(id, request));
    }

    @PostMapping("/{id}/refund/approve")
    public R<OrderView> approveRefund(@PathVariable Long id, @RequestBody(required = false) RefundDecisionRequest request) {
        return R.ok("退款已通过", orderService.approveRefund(id, request == null ? null : request.remark()));
    }

    @PostMapping("/{id}/refund/reject")
    public R<OrderView> rejectRefund(@PathVariable Long id, @RequestBody(required = false) RefundDecisionRequest request) {
        return R.ok("已驳回退款申请", orderService.rejectRefund(id, request == null ? null : request.remark()));
    }
}
