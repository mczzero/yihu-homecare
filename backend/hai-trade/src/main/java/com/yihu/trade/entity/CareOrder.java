package com.yihu.trade.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("care_order")
public class CareOrder {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String orderNo;
    private String idempotencyKey;
    private Long userId;
    private String userName;
    private String orderType;
    private String status;
    private Long addressId;
    private String addressText;
    private String contactName;
    private String contactPhone;
    private LocalDate appointmentDate;
    private String appointmentTime;
    private Long familyMemberId;
    private String patientName;
    private String healthSnapshot;
    private String serviceNote;
    private BigDecimal itemsAmount;
    private BigDecimal discountAmount;
    private BigDecimal payableAmount;
    private String paidMethod;
    private LocalDateTime paidAt;
    private Long caregiverId;
    private String caregiverName;
    private String refundReason;
    private String refundPrevStatus;
    private String refundRemark;
    private LocalDateTime refundRequestedAt;
    private LocalDateTime refundedAt;
    private LocalDateTime completedAt;
    private String cancelReason;
    private LocalDateTime cancelledAt;
    private Integer reviewed;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
