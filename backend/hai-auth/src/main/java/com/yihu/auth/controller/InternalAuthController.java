package com.yihu.auth.controller;

import com.yihu.auth.dto.AuthDtos.*;
import com.yihu.auth.entity.Address;
import com.yihu.auth.entity.FamilyMember;
import com.yihu.auth.service.AuthService;
import com.yihu.common.BizException;
import com.yihu.common.R;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/internal/auth")
public class InternalAuthController {
    private final AuthService authService;
    private final String internalKey;

    public InternalAuthController(AuthService authService, @Value("${app.internal-key}") String internalKey) {
        this.authService = authService;
        this.internalKey = internalKey;
    }

    @GetMapping("/address/{id}")
    public R<Address> address(@PathVariable Long id, @RequestParam Long userId, @RequestHeader(value = "X-Internal-Key", required = false) String key) {
        checkKey(key);
        return R.ok(authService.requireAddress(id, userId));
    }

    @GetMapping("/family/{id}")
    public R<FamilyMember> family(@PathVariable Long id, @RequestParam Long userId, @RequestHeader(value = "X-Internal-Key", required = false) String key) {
        checkKey(key);
        return R.ok(authService.requireFamily(id, userId));
    }

    @GetMapping("/stats")
    public R<Map<String, Object>> stats(@RequestHeader(value = "X-Internal-Key", required = false) String key) {
        checkKey(key);
        return R.ok(authService.stats());
    }

    @GetMapping("/users/{id}")
    public R<UserView> user(@PathVariable Long id, @RequestHeader(value = "X-Internal-Key", required = false) String key) {
        checkKey(key);
        return R.ok(authService.me(id));
    }

    @PostMapping("/staff-accounts")
    public R<StaffAccountResult> createStaffAccount(@RequestHeader(value = "X-Internal-Key", required = false) String key,
                                                    @Valid @RequestBody StaffAccountRequest request) {
        checkKey(key);
        return R.ok(authService.createStaffAccount(request));
    }

    @PostMapping("/users/{id}/status")
    public R<Void> changeUserStatus(@PathVariable Long id, @Valid @RequestBody StatusRequest request,
                                    @RequestHeader(value = "X-Internal-Key", required = false) String key) {
        checkKey(key);
        authService.internalChangeUserStatus(id, request.status());
        return R.ok();
    }

    private void checkKey(String key) {
        if (!internalKey.equals(key)) {
            throw new BizException(403, "内部接口凭证无效");
        }
    }
}
