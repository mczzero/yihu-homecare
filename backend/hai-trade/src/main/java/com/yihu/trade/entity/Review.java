package com.yihu.trade.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("review")
public class Review {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long orderId;
    private Long userId;
    private String userName;
    private String itemType;
    private Long itemId;
    private String itemName;
    private Integer rating;
    private String content;
    private String tags;
    private String reply;
    private Integer status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
