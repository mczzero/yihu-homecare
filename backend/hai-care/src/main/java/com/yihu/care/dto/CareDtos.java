package com.yihu.care.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public final class CareDtos {
    private CareDtos() {
    }

    public record CaregiverCreateRequest(
            @NotBlank(message = "请填写服务人员姓名") @Size(max = 30, message = "姓名过长") String name,
            @NotBlank(message = "请填写职称或岗位") @Size(max = 60, message = "职称过长") String title,
            @NotBlank(message = "请填写擅长领域") @Size(max = 300, message = "擅长领域过长") String specialties,
            @NotBlank(message = "请填写服务标签") @Size(max = 300, message = "服务标签过长") String tags,
            @Size(max = 300, message = "持证信息过长") String certifications,
            @NotBlank(message = "请填写个人简介") @Size(max = 1000, message = "个人简介过长") String intro,
            @NotNull(message = "请填写从业年限") @Min(value = 0, message = "从业年限不正确") @Max(value = 60, message = "从业年限不正确") Integer years,
            String avatarColor,
            @NotBlank(message = "请填写登录账号")
            @Pattern(regexp = "^[a-zA-Z0-9_]{3,20}$", message = "登录账号为 3-20 位字母、数字或下划线") String username,
            @NotBlank(message = "请填写手机号")
            @Pattern(regexp = "^1[3-9]\\d{9}$", message = "请输入正确的 11 位手机号") String phone,
            String password) {
    }

    public record CaregiverUpdateRequest(
            @NotBlank(message = "请填写服务人员姓名") @Size(max = 30, message = "姓名过长") String name,
            @NotBlank(message = "请填写职称或岗位") @Size(max = 60, message = "职称过长") String title,
            @NotBlank(message = "请填写擅长领域") @Size(max = 300, message = "擅长领域过长") String specialties,
            @NotBlank(message = "请填写服务标签") @Size(max = 300, message = "服务标签过长") String tags,
            @Size(max = 300, message = "持证信息过长") String certifications,
            @NotBlank(message = "请填写个人简介") @Size(max = 1000, message = "个人简介过长") String intro,
            @NotNull(message = "请填写从业年限") @Min(value = 0, message = "从业年限不正确") @Max(value = 60, message = "从业年限不正确") Integer years,
            String avatarColor) {
    }

    public record CompleteRequest(
            @NotBlank(message = "请填写本次服务小结") @Size(max = 1200, message = "服务小结不能超过 1200 个字") String summary,
            @Size(max = 500, message = "生命体征记录不能超过 500 个字") String vitalSigns,
            @Size(max = 1200, message = "健康观察不能超过 1200 个字") String healthObservation,
            @Size(max = 1200, message = "照护建议不能超过 1200 个字") String advice,
            @NotNull(message = "请填写实际服务时长") @Min(value = 1, message = "实际时长至少 1 分钟") @Max(value = 600, message = "实际时长不能超过 600 分钟") Integer actualDuration) {
    }

    public record StatusRequest(@NotNull(message = "缺少状态") @Min(value = 0, message = "状态不正确") @Max(value = 1, message = "状态不正确") Integer status) {
    }

    public record AssignRequest(Long orderId, Long caregiverId, String orderNo, Long userId, String userName,
                                String addressText, String contactName, String contactPhone, String patientName,
                                String healthSnapshot, String serviceNote, String itemSummary,
                                LocalDate appointmentDate, String appointmentTime) {
    }

    public record AssignmentStatusRequest(String status) {
    }

    public record ChangeStatusRequest(String status, String operator, String detail) {
    }

    public record StaffAccountRequest(String username, String phone, String nickname, String password) {
    }
}
