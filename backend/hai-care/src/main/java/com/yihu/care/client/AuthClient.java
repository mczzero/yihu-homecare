package com.yihu.care.client;

import com.yihu.care.dto.CareDtos.StaffAccountRequest;
import com.yihu.care.dto.CareDtos.StatusRequest;
import com.yihu.common.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@FeignClient(name = "hai-auth", url = "${clients.auth.url:http://127.0.0.1:9001}")
public interface AuthClient {
    @PostMapping("/internal/auth/staff-accounts")
    R<Map<String, Object>> createStaffAccount(@RequestBody StaffAccountRequest request);

    @PostMapping("/internal/auth/users/{id}/status")
    R<Void> changeUserStatus(@PathVariable("id") Long id, @RequestBody StatusRequest request);
}
