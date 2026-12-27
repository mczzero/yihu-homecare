package com.yihu.care.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("caregiver")
public class Caregiver {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String name;
    private String title;
    private String specialties;
    private String tags;
    private String certifications;
    private String intro;
    private Integer years;
    private BigDecimal rating;
    private Integer ordersCount;
    private String avatarColor;
    private Integer status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
