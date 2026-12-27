package com.yihu.trade.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;

@Data
@TableName("order_item")
public class OrderItem {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long orderId;
    private String itemType;
    private Long itemId;
    private String name;
    private String subtitle;
    private String unit;
    private String coverKey;
    private BigDecimal price;
    private Integer quantity;
    private BigDecimal subtotal;
    private Integer duration;
    private Long categoryId;
    private String categoryName;
}
