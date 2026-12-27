package com.yihu.trade.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 交易服务的 Redis 增强：下单幂等占位、未支付订单截止时间 ZSET。
 * 所有能力在 Redis 不可用时快速降级，数据库状态与定时补偿任务仍是最终保障。
 */
@Slf4j
@Service
public class TradeRedisService {
    private static final String IDEMPOTENCY_PREFIX = "yihu:trade:order:idem:";
    private static final String UNPAID_ZSET = "yihu:trade:unpaid";
    private static final Duration IDEMPOTENCY_TTL = Duration.ofSeconds(30);
    private static final long RETRY_INTERVAL_MILLIS = 5000L;

    private final StringRedisTemplate redisTemplate;
    private final boolean enabled;
    private final AtomicLong redisRetryAfter = new AtomicLong(0L);

    public TradeRedisService(StringRedisTemplate redisTemplate,
                             @Value("${app.redis.enabled:true}") boolean enabled) {
        this.redisTemplate = redisTemplate;
        this.enabled = enabled;
    }

    /**
     * 返回 TRUE=获得处理权，FALSE=另一个相同幂等键的请求正在处理，null=Redis 未启用或不可用。
     */
    public Boolean tryLockIdempotency(Long userId, String key) {
        if (!redisActive()) {
            return null;
        }
        try {
            return Boolean.TRUE.equals(redisTemplate.opsForValue()
                    .setIfAbsent(idemKey(userId, key), "1", IDEMPOTENCY_TTL));
        } catch (Exception ex) {
            markRedisFailure("幂等防重占位", ex);
            return null;
        }
    }

    public void releaseIdempotency(Long userId, String key) {
        if (!redisActive()) {
            return;
        }
        try {
            redisTemplate.delete(idemKey(userId, key));
        } catch (Exception ex) {
            markRedisFailure("释放幂等占位", ex);
        }
    }

    public void enqueueUnpaid(Long orderId, long deadlineMillis) {
        if (!redisActive()) {
            return;
        }
        try {
            redisTemplate.opsForZSet().add(UNPAID_ZSET, String.valueOf(orderId), deadlineMillis);
        } catch (Exception ex) {
            markRedisFailure("写入未支付订单到期时间", ex);
        }
    }

    public void removeUnpaid(Long orderId) {
        if (!redisActive()) {
            return;
        }
        try {
            redisTemplate.opsForZSet().remove(UNPAID_ZSET, String.valueOf(orderId));
        } catch (Exception ex) {
            markRedisFailure("移除未支付订单到期项", ex);
        }
    }

    /**
     * 取出已到达支付截止时间的订单号；Redis 未启用或不可用时返回 null，调用方应回退到数据库扫描。
     */
    public List<Long> dueUnpaid(long nowMillis, int limit) {
        if (!redisActive()) {
            return null;
        }
        try {
            Set<String> members = redisTemplate.opsForZSet().rangeByScore(UNPAID_ZSET, 0, nowMillis, 0, limit);
            if (members == null || members.isEmpty()) {
                return List.of();
            }
            return members.stream().map(member -> {
                try {
                    return Long.valueOf(Objects.requireNonNull(member));
                } catch (Exception ex) {
                    return null;
                }
            }).filter(Objects::nonNull).toList();
        } catch (Exception ex) {
            markRedisFailure("读取到期未支付订单", ex);
            return null;
        }
    }

    public boolean isRedisActive() {
        return redisActive();
    }

    private String idemKey(Long userId, String key) {
        return IDEMPOTENCY_PREFIX + userId + ":" + key;
    }

    private boolean redisActive() {
        return enabled && System.currentTimeMillis() >= redisRetryAfter.get();
    }

    private void markRedisFailure(String action, Throwable error) {
        long now = System.currentTimeMillis();
        long previous = redisRetryAfter.getAndSet(now + RETRY_INTERVAL_MILLIS);
        if (previous <= now) {
            log.warn("Redis {}失败，接下来 {}ms 内自动降级：{}", action, RETRY_INTERVAL_MILLIS, error.getMessage());
        }
    }
}
