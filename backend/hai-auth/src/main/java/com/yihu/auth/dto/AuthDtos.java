package com.yihu.auth.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public final class AuthDtos {
    private AuthDtos() {
    }

    public record LoginRequest(
            @NotBlank(message = "请输入账号或手机号") String account,
            @NotBlank(message = "请输入密码") String password) {
    }

    public record RegisterRequest(
            @NotBlank(message = "请输入用户名")
            @Pattern(regexp = "^[a-zA-Z0-9_]{3,20}$", message = "用户名为 3-20 位字母、数字或下划线") String username,
            @NotBlank(message = "请输入手机号")
            @Pattern(regexp = "^1[3-9]\\d{9}$", message = "请输入正确的 11 位手机号") String phone,
            @NotBlank(message = "请输入密码") @Size(min = 6, max = 30, message = "密码长度为 6-30 位") String password,
            @NotBlank(message = "请输入称呼") @Size(max = 20, message = "称呼不能超过 20 个字") String nickname) {
    }

    public record ProfileRequest(
            @NotBlank(message = "请输入称呼") @Size(max = 20, message = "称呼不能超过 20 个字") String nickname,
            @NotBlank(message = "请输入手机号")
            @Pattern(regexp = "^1[3-9]\\d{9}$", message = "请输入正确的 11 位手机号") String phone) {
    }

    public record ChangePasswordRequest(
            @NotBlank(message = "请输入原密码") String oldPassword,
            @NotBlank(message = "请输入新密码") @Size(min = 6, max = 30, message = "新密码长度为 6-30 位") String newPassword) {
    }

    public record StatusRequest(
            @NotNull(message = "缺少状态") @Min(value = 0, message = "状态不正确") @Max(value = 1, message = "状态不正确") Integer status) {
    }

    public record AddressRequest(
            @NotBlank(message = "请输入联系人") @Size(max = 20, message = "联系人姓名过长") String contactName,
            @NotBlank(message = "请输入联系电话")
            @Pattern(regexp = "^1[3-9]\\d{9}$", message = "请输入正确的 11 位联系电话") String contactPhone,
            @NotBlank(message = "请输入所在地区") @Size(max = 80, message = "所在地区过长") String region,
            @NotBlank(message = "请输入详细地址") @Size(max = 200, message = "详细地址过长") String detail,
            @Size(max = 10, message = "地址标签过长") String tag,
            Boolean isDefault) {
    }

    public record FamilyRequest(
            @NotBlank(message = "请输入姓名") @Size(max = 20, message = "姓名过长") String name,
            @NotBlank(message = "请选择与本人关系") @Size(max = 20, message = "关系描述过长") String relation,
            @NotBlank(message = "请选择性别") String gender,
            @NotNull(message = "请输入年龄") @Min(value = 0, message = "年龄不正确") @Max(value = 120, message = "年龄不正确") Integer age,
            @Pattern(regexp = "^$|^1[3-9]\\d{9}$", message = "请输入正确的手机号") String phone,
            @Size(max = 200, message = "过敏史内容过长") String allergies,
            @Size(max = 500, message = "既往病史内容过长") String medicalHistory,
            @Size(max = 30, message = "行动能力描述过长") String mobility,
            @Size(max = 500, message = "照护备注内容过长") String careNotes) {
    }

    public record FavoriteRequest(@NotBlank(message = "缺少收藏类型") String targetType, @NotNull(message = "缺少收藏对象") Long targetId) {
    }

    public record StaffAccountRequest(
            @NotBlank(message = "请填写登录账号") @Pattern(regexp = "^[a-zA-Z0-9_]{3,20}$", message = "登录账号为 3-20 位字母、数字或下划线") String username,
            @NotBlank(message = "请填写手机号") @Pattern(regexp = "^1[3-9]\\d{9}$", message = "请输入正确的 11 位手机号") String phone,
            @NotBlank(message = "请填写姓名") String nickname,
            String password) {
    }

    public record UserView(Long id, String username, String nickname, String phone, String role, Integer status, LocalDateTime createdAt) {
    }

    public record LoginResponse(String token, UserView user) {
    }

    public record FavoriteResult(boolean favorited) {
    }

    public record StaffAccountResult(Long id, String username, String nickname, String phone) {
    }
}
