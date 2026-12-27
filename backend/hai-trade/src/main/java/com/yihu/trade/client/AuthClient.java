package com.yihu.trade.client;

import com.yihu.common.R;
import com.yihu.trade.dto.TradeDtos.AddressSnapshot;
import com.yihu.trade.dto.TradeDtos.FamilySnapshot;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Map;

@FeignClient(name = "hai-auth", url = "${clients.auth.url:http://127.0.0.1:9001}")
public interface AuthClient {
    @GetMapping("/internal/auth/address/{id}")
    R<AddressSnapshot> address(@PathVariable("id") Long id, @RequestParam("userId") Long userId);

    @GetMapping("/internal/auth/family/{id}")
    R<FamilySnapshot> family(@PathVariable("id") Long id, @RequestParam("userId") Long userId);

    @GetMapping("/internal/auth/users/{id}")
    R<Map<String, Object>> user(@PathVariable("id") Long id);

    @GetMapping("/internal/auth/stats")
    R<Map<String, Object>> stats();
}
