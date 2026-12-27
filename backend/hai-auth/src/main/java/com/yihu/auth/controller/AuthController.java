package com.yihu.auth.controller;

import com.yihu.auth.dto.AuthDtos.*;
import com.yihu.auth.service.AuthService;
import com.yihu.common.R;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public R<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return R.ok("登录成功", authService.login(request));
    }

    @PostMapping("/register")
    public R<LoginResponse> register(@Valid @RequestBody RegisterRequest request) {
        return R.ok("注册成功", authService.register(request));
    }

    @PostMapping("/logout")
    public R<Map<String, Object>> logout(@RequestHeader(value = "Authorization", required = false) String authorization) {
        return R.ok("已退出登录", authService.logout(authorization));
    }

    @GetMapping("/me")
    public R<UserView> me(@RequestHeader("X-User-Id") Long userId) {
        return R.ok(authService.me(userId));
    }

    @PutMapping("/me")
    public R<UserView> updateProfile(@RequestHeader("X-User-Id") Long userId, @Valid @RequestBody ProfileRequest request) {
        return R.ok("个人资料已更新", authService.updateProfile(userId, request));
    }

    @PutMapping("/password")
    public R<Void> changePassword(@RequestHeader("X-User-Id") Long userId, @Valid @RequestBody ChangePasswordRequest request) {
        authService.changePassword(userId, request);
        return R.ok("密码修改成功", null);
    }
}
