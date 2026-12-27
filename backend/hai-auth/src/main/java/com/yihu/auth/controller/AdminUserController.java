package com.yihu.auth.controller;

import com.yihu.auth.dto.AuthDtos.*;
import com.yihu.auth.service.AuthService;
import com.yihu.common.PageResult;
import com.yihu.common.R;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth/admin/users")
public class AdminUserController {
    private final AuthService authService;

    public AdminUserController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping
    public R<PageResult<UserView>> list(@RequestParam(required = false) String keyword,
                                        @RequestParam(required = false) String role,
                                        @RequestParam(required = false) Integer status,
                                        @RequestParam(defaultValue = "1") long page,
                                        @RequestParam(defaultValue = "10") long size) {
        return R.ok(authService.adminList(keyword, role, status, page, size));
    }

    @PatchMapping("/{id}/status")
    public R<Void> changeStatus(@RequestHeader("X-User-Id") Long adminId, @PathVariable Long id,
                                @Valid @RequestBody StatusRequest request) {
        authService.adminChangeStatus(adminId, id, request.status());
        return R.ok("用户状态已更新", null);
    }
}
