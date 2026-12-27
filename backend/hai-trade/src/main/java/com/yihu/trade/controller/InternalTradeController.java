package com.yihu.trade.controller;

import com.yihu.common.BizException;
import com.yihu.common.R;
import com.yihu.trade.dto.TradeDtos.ChangeStatusRequest;
import com.yihu.trade.service.OrderService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/internal/trade")
public class InternalTradeController {
    private final OrderService orderService;
    private final String internalKey;

    public InternalTradeController(OrderService orderService, @Value("${app.internal-key}") String internalKey) {
        this.orderService = orderService;
        this.internalKey = internalKey;
    }

    @PostMapping("/orders/{id}/status")
    public R<Void> changeStatus(@PathVariable Long id, @RequestBody ChangeStatusRequest request,
                                @RequestHeader(value = "X-Internal-Key", required = false) String key) {
        checkKey(key);
        orderService.changeStatusByStaff(id, request);
        return R.ok();
    }

    private void checkKey(String key) {
        if (!internalKey.equals(key)) {
            throw new BizException(403, "内部接口凭证无效");
        }
    }
}
