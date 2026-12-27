package com.yihu.care.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("service_record")
public class ServiceRecord {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long orderId;
    private Long assignmentId;
    private Long caregiverId;
    private String summary;
    private String vitalSigns;
    private String healthObservation;
    private String advice;
    private Integer actualDuration;
    private LocalDateTime servedAt;
}
