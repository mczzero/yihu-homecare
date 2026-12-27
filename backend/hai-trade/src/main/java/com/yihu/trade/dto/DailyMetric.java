package com.yihu.trade.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class DailyMetric {
    private LocalDate day;
    private BigDecimal amount;
    private Long orders;
}
