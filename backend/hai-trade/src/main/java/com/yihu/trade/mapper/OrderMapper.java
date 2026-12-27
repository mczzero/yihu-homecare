package com.yihu.trade.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yihu.trade.dto.CategoryMetric;
import com.yihu.trade.dto.DailyMetric;
import com.yihu.trade.dto.StaffMetric;
import com.yihu.trade.dto.StatusMetric;
import com.yihu.trade.entity.CareOrder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface OrderMapper extends BaseMapper<CareOrder> {
    @Select("SELECT CAST(paid_at AS DATE) AS \"day\", COALESCE(SUM(payable_amount), 0) AS \"amount\", COUNT(*) AS \"orders\" " +
            "FROM care_order WHERE paid_at >= #{start} AND status IN ('PAID','ASSIGNED','IN_SERVICE','COMPLETED') " +
            "GROUP BY CAST(paid_at AS DATE) ORDER BY CAST(paid_at AS DATE)")
    List<DailyMetric> dailyRevenue(@Param("start") LocalDateTime start);

    @Select("SELECT COALESCE(i.category_name, '康护套餐') AS \"name\", COALESCE(SUM(i.subtotal), 0) AS \"amount\", COALESCE(SUM(i.quantity), 0) AS \"orders\" " +
            "FROM order_item i JOIN care_order o ON o.id = i.order_id " +
            "WHERE o.status IN ('PAID','ASSIGNED','IN_SERVICE','COMPLETED') AND i.item_type <> 'PRODUCT' " +
            "GROUP BY i.category_name ORDER BY SUM(i.subtotal) DESC")
    List<CategoryMetric> categorySales();

    @Select("SELECT caregiver_id AS \"caregiverId\", COUNT(*) AS \"completed\", COALESCE(SUM(payable_amount), 0) AS \"revenue\" " +
            "FROM care_order WHERE status = 'COMPLETED' AND caregiver_id IS NOT NULL GROUP BY caregiver_id")
    List<StaffMetric> staffPerformance();

    @Select("SELECT status AS \"status\", COUNT(*) AS \"total\" FROM care_order GROUP BY status")
    List<StatusMetric> statusCounts();

    @Select("SELECT COALESCE(SUM(payable_amount), 0) FROM care_order WHERE status IN ('PAID','ASSIGNED','IN_SERVICE','COMPLETED')")
    BigDecimal sumValidRevenue();

    @Select("SELECT COALESCE(SUM(payable_amount), 0) FROM care_order WHERE status IN ('PAID','ASSIGNED','IN_SERVICE','COMPLETED') AND paid_at >= #{start}")
    BigDecimal sumRevenueSince(@Param("start") LocalDateTime start);
}
