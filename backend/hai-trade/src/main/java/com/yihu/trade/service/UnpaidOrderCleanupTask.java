package com.yihu.trade.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yihu.trade.entity.CareOrder;
import com.yihu.trade.mapper.OrderMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 未支付订单自动取消：
 * 1）Redis 可用时优先消费 ZSET 到期项，取消更及时；
 * 2）Redis 关闭或不可用时在每次清理任务中直接扫描数据库；
 * 3）即使 Redis 数据丢失，也会按较长间隔做数据库补偿扫描，最终保证状态正确。
 */
@Slf4j
@Component
public class UnpaidOrderCleanupTask {
    private final OrderMapper orderMapper;
    private final OrderService orderService;
    private final TradeRedisService redisService;
    private final long timeoutSeconds;

    public UnpaidOrderCleanupTask(OrderMapper orderMapper, OrderService orderService, TradeRedisService redisService,
                                  @Value("${app.order.unpaid-timeout-seconds:3600}") long timeoutSeconds) {
        this.orderMapper = orderMapper;
        this.orderService = orderService;
        this.redisService = redisService;
        this.timeoutSeconds = Math.max(5L, timeoutSeconds);
    }

    @Scheduled(fixedDelayString = "${app.order.unpaid-cleanup-interval-ms:15000}",
            initialDelayString = "${app.order.unpaid-cleanup-initial-delay-ms:15000}")
    public void cleanupExpired() {
        List<Long> dueIds = redisService.dueUnpaid(System.currentTimeMillis(), 100);
        if (dueIds == null) {
            // Redis 未启用或暂时不可用：直接以数据库为准执行清理
            cancelExpiredFromDatabase();
            return;
        }
        int cancelled = 0;
        for (Long orderId : dueIds) {
            try {
                if (orderService.cancelExpiredOrder(orderId)) {
                    cancelled++;
                } else {
                    redisService.removeUnpaid(orderId);
                }
            } catch (Exception ex) {
                log.warn("自动取消超时订单 {} 失败，将稍后重试：{}", orderId, ex.getMessage());
            }
        }
        if (cancelled > 0) {
            log.info("Redis ZSET 自动取消 {} 笔超时未支付订单", cancelled);
        }
    }

    @Scheduled(fixedDelayString = "${app.order.unpaid-reconcile-interval-ms:300000}",
            initialDelayString = "${app.order.unpaid-reconcile-initial-delay-ms:60000}")
    public void reconcileExpiredFromDatabase() {
        // Redis 不可用时 cleanupExpired 每次都会做数据库扫描，这里无需重复
        if (redisService.isRedisActive()) {
            cancelExpiredFromDatabase();
        }
    }

    private void cancelExpiredFromDatabase() {
        LocalDateTime cutoff = LocalDateTime.now().minusSeconds(timeoutSeconds);
        List<CareOrder> expired = orderMapper.selectList(new LambdaQueryWrapper<CareOrder>()
                .eq(CareOrder::getStatus, "PENDING_PAYMENT")
                .lt(CareOrder::getCreatedAt, cutoff)
                .orderByAsc(CareOrder::getCreatedAt)
                .last("LIMIT 100"));
        int cancelled = 0;
        for (CareOrder order : expired) {
            try {
                if (orderService.cancelExpiredOrder(order.getId())) {
                    cancelled++;
                }
            } catch (Exception ex) {
                log.warn("数据库补偿扫描取消超时订单 {} 失败，将稍后重试：{}", order.getId(), ex.getMessage());
            }
        }
        if (cancelled > 0) {
            log.info("数据库补偿扫描自动取消 {} 笔超时未支付订单", cancelled);
        }
    }
}
