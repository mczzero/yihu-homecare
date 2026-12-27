package com.yihu.auth.controller;

import com.yihu.auth.dto.AuthDtos.*;
import com.yihu.auth.entity.Address;
import com.yihu.auth.entity.FamilyMember;
import com.yihu.auth.entity.Favorite;
import com.yihu.auth.service.AuthService;
import com.yihu.common.R;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/auth")
public class AccountController {
    private final AuthService authService;

    public AccountController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/addresses")
    public R<List<Address>> addresses(@RequestHeader("X-User-Id") Long userId) {
        return R.ok(authService.addresses(userId));
    }

    @PostMapping("/addresses")
    public R<Address> addAddress(@RequestHeader("X-User-Id") Long userId, @Valid @RequestBody AddressRequest request) {
        return R.ok("地址已保存", authService.addAddress(userId, request));
    }

    @PutMapping("/addresses/{id}")
    public R<Address> updateAddress(@RequestHeader("X-User-Id") Long userId, @PathVariable Long id,
                                    @Valid @RequestBody AddressRequest request) {
        return R.ok("地址已更新", authService.updateAddress(userId, id, request));
    }

    @DeleteMapping("/addresses/{id}")
    public R<Void> deleteAddress(@RequestHeader("X-User-Id") Long userId, @PathVariable Long id) {
        authService.deleteAddress(userId, id);
        return R.ok("地址已删除", null);
    }

    @GetMapping("/family")
    public R<List<FamilyMember>> family(@RequestHeader("X-User-Id") Long userId) {
        return R.ok(authService.family(userId));
    }

    @PostMapping("/family")
    public R<FamilyMember> addFamily(@RequestHeader("X-User-Id") Long userId, @Valid @RequestBody FamilyRequest request) {
        return R.ok("健康档案已建立", authService.addFamily(userId, request));
    }

    @PutMapping("/family/{id}")
    public R<FamilyMember> updateFamily(@RequestHeader("X-User-Id") Long userId, @PathVariable Long id,
                                        @Valid @RequestBody FamilyRequest request) {
        return R.ok("健康档案已更新", authService.updateFamily(userId, id, request));
    }

    @DeleteMapping("/family/{id}")
    public R<Void> deleteFamily(@RequestHeader("X-User-Id") Long userId, @PathVariable Long id) {
        authService.deleteFamily(userId, id);
        return R.ok("健康档案已删除", null);
    }

    @GetMapping("/favorites")
    public R<List<Favorite>> favorites(@RequestHeader("X-User-Id") Long userId) {
        return R.ok(authService.favorites(userId));
    }

    @PostMapping("/favorites/toggle")
    public R<FavoriteResult> toggleFavorite(@RequestHeader("X-User-Id") Long userId, @Valid @RequestBody FavoriteRequest request) {
        FavoriteResult result = authService.toggleFavorite(userId, request);
        return R.ok(result.favorited() ? "已加入收藏" : "已取消收藏", result);
    }
}
