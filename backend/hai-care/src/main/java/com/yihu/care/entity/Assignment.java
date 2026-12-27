package com.yihu.care.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("assignment")
public class Assignment {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long orderId;
    private String orderNo;
    private Long userId;
    private String userName;
    private Long caregiverId;
    private String caregiverName;
    private String addressText;
    private String contactName;
    private String contactPhone;
    private String patientName;
    private String healthSnapshot;
    private String serviceNote;
    private String itemSummary;
    private LocalDate appointmentDate;
    private String appointmentTime;
    private String status;
    private LocalDateTime assignedAt;
    private LocalDateTime acceptedAt;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
}
