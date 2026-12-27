package com.yihu.trade.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class StaffMetric {
    private Long caregiverId;
    private Long completed;
    private BigDecimal revenue;
}
