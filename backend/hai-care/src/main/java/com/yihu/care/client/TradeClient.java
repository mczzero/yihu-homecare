package com.yihu.care.client;

import com.yihu.care.dto.CareDtos.ChangeStatusRequest;
import com.yihu.common.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "hai-trade", url = "${clients.trade.url:http://127.0.0.1:9003}")
public interface TradeClient {
    @PostMapping("/internal/trade/orders/{id}/status")
    R<Void> changeOrderStatus(@PathVariable("id") Long id, @RequestBody ChangeStatusRequest request);
}
