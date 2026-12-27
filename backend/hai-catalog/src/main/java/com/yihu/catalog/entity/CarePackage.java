package com.yihu.catalog.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("care_package")
public class CarePackage implements Serializable {
    private static final long serialVersionUID = 1L;
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private String subtitle;
    private String description;
    private BigDecimal price;
    private BigDecimal originalPrice;
    private String unit;
    @TableField("service_period")
    private String period;
    private String coverKey;
    private String tags;
    private String highlights;
    private Integer sales;
    private Integer status;
    private Integer isFeatured;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
