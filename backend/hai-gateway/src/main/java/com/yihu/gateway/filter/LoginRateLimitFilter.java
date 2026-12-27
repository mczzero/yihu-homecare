package com.yihu.gateway.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.yihu.common.R;
import com.yihu.gateway.service.GatewayRedisService;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;

/**
 * 登录 / 注册接口的 IP 级固定窗口限流。Redis 不可用时自动放行，不阻断正常登录。
 */
@Component
public class LoginRateLimitFilter implements GlobalFilter, Ordered {
    private final GatewayRedisService redisService;
    private final ObjectMapper objectMapper;

    public LoginRateLimitFilter(GatewayRedisService redisService, ObjectMapper objectMapper) {
        this.redisService = redisService;
        this.objectMapper = objectMapper;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();
        boolean guarded = HttpMethod.POST.equals(request.getMethod())
                && (path.equals("/api/auth/login") || path.equals("/api/auth/register"));
        if (!guarded || !redisService.isEnabled()) {
            return chain.filter(exchange);
        }
        String ip = request.getRemoteAddress() == null ? "unknown" : request.getRemoteAddress().getAddress() != null
                ? request.getRemoteAddress().getAddress().getHostAddress() : request.getRemoteAddress().getHostString();
        return redisService.incrementLoginRate(ip).flatMap(count -> {
            if (count > 0 && count > redisService.getLoginRateLimit()) {
                exchange.getResponse().getHeaders().set("Retry-After", "60");
                return writeRateLimitError(exchange);
            }
            return chain.filter(exchange);
        });
    }

    private Mono<Void> writeRateLimitError(ServerWebExchange exchange) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.TOO_MANY_REQUESTS);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        try {
            byte[] bytes = objectMapper.writeValueAsString(R.error(429, "操作过于频繁，请稍后再试")).getBytes(StandardCharsets.UTF_8);
            DataBuffer buffer = response.bufferFactory().wrap(bytes);
            return response.writeWith(Mono.just(buffer));
        } catch (Exception ex) {
            return response.setComplete();
        }
    }

    @Override
    public int getOrder() {
        return -200;
    }
}
