package com.yihu.trade.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class CategoryMetric {
    private String name;
    private BigDecimal amount;
    private Long orders;
}
