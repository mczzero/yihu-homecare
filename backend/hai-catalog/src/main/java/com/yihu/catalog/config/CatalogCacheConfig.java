package com.yihu.catalog.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.CachingConfigurer;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.interceptor.CacheErrorHandler;
import org.springframework.cache.interceptor.KeyGenerator;
import org.springframework.cache.interceptor.SimpleCacheErrorHandler;
import org.springframework.cache.support.NoOpCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.JdkSerializationRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import java.time.Duration;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 读多写少的服务目录缓存：
 * - Redis 可用时使用 RedisCacheManager（JDK 序列化 + 分缓存 TTL）；
 * - 关闭 Redis 增强时使用 NoOpCacheManager，保持行为一致；
 * - Redis 运行中故障时由 CacheErrorHandler 记录日志并回源数据库。
 */
@Slf4j
@Configuration
@EnableCaching
public class CatalogCacheConfig implements CachingConfigurer {
    public static final String KEY_GENERATOR = "catalogKeyGenerator";

    @Bean(KEY_GENERATOR)
    public KeyGenerator catalogKeyGenerator() {
        return (target, method, params) -> Arrays.deepToString(params);
    }

    @Bean
    @ConditionalOnProperty(name = "app.redis.enabled", havingValue = "true", matchIfMissing = true)
    public CacheManager redisCacheManager(RedisConnectionFactory connectionFactory) {
        RedisCacheConfiguration defaults = RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofMinutes(15))
                .disableCachingNullValues()
                .prefixCacheNameWith("yihu:catalog:")
                .serializeKeysWith(RedisSerializationContext.SerializationPair.fromSerializer(new StringRedisSerializer()))
                .serializeValuesWith(RedisSerializationContext.SerializationPair.fromSerializer(
                        new JdkSerializationRedisSerializer(getClass().getClassLoader())));
        Map<String, RedisCacheConfiguration> configurations = new LinkedHashMap<>();
        configurations.put("catalogHome", defaults.entryTtl(Duration.ofMinutes(10)));
        configurations.put("catalogServices", defaults.entryTtl(Duration.ofMinutes(15)));
        configurations.put("catalogProducts", defaults.entryTtl(Duration.ofMinutes(5)));
        configurations.put("catalogPackages", defaults.entryTtl(Duration.ofMinutes(30)));
        configurations.put("catalogCategories", defaults.entryTtl(Duration.ofMinutes(60)));
        return RedisCacheManager.builder(connectionFactory)
                .cacheDefaults(defaults)
                .withInitialCacheConfigurations(configurations)
                .transactionAware()
                .build();
    }

    @Bean
    @ConditionalOnProperty(name = "app.redis.enabled", havingValue = "false")
    public CacheManager noOpCacheManager() {
        return new NoOpCacheManager();
    }

    @Override
    public CacheErrorHandler errorHandler() {
        return new SimpleCacheErrorHandler() {
            @Override
            public void handleCacheGetError(RuntimeException exception, Cache cache, Object key) {
                log.warn("Redis 缓存读取失败，已回源数据库（cache={}, key={}）：{}", cache.getName(), key, exception.getMessage());
            }

            @Override
            public void handleCachePutError(RuntimeException exception, Cache cache, Object key, Object value) {
                log.warn("Redis 缓存写入失败，本次请求正常返回（cache={}, key={}）：{}", cache.getName(), key, exception.getMessage());
            }

            @Override
            public void handleCacheEvictError(RuntimeException exception, Cache cache, Object key) {
                log.warn("Redis 缓存清理失败（cache={}, key={}）：{}", cache.getName(), key, exception.getMessage());
            }

            @Override
            public void handleCacheClearError(RuntimeException exception, Cache cache) {
                log.warn("Redis 缓存清空失败（cache={}）：{}", cache.getName(), exception.getMessage());
            }
        };
    }
}
