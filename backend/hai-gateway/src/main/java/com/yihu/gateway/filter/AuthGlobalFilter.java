package com.yihu.gateway.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.yihu.common.JwtPayload;
import com.yihu.common.JwtUtils;
import com.yihu.common.R;
import com.yihu.gateway.service.GatewayRedisService;
import io.jsonwebtoken.JwtException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.regex.Pattern;

/**
 * 统一入口鉴权：校验 JWT、做角色隔离，并用可信请求头向下游透传用户身份。
 * 下游服务端口只用于本机/内网通信，公网部署时应仅暴露网关。
 */
@Component
public class AuthGlobalFilter implements GlobalFilter, Ordered {
    private static final List<Pattern> PUBLIC_GET = List.of(
            Pattern.compile("^/api/catalog/(home|categories|services(/\\d+)?|products(/\\d+)?|packages(/\\d+)?)$"),
            Pattern.compile("^/api/care/caregivers(/\\d+)?$"),
            Pattern.compile("^/api/trade/reviews(/featured)?$")
    );
    private final JwtUtils jwtUtils;
    private final ObjectMapper objectMapper;
    private final GatewayRedisService redisService;

    public AuthGlobalFilter(@Value("${app.jwt.secret}") String secret,
                            @Value("${app.jwt.ttl-seconds:604800}") long ttlSeconds,
                            @Value("${app.jwt.issuer:yihu-homecare}") String issuer,
                            ObjectMapper objectMapper,
                            GatewayRedisService redisService) {
        this.jwtUtils = new JwtUtils(secret, ttlSeconds, issuer);
        this.objectMapper = objectMapper;
        this.redisService = redisService;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();
        HttpMethod method = request.getMethod();

        if (HttpMethod.OPTIONS.equals(method) || isPublic(path, method)) {
            return chain.filter(exchange);
        }

        String auth = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (auth == null || !auth.startsWith("Bearer ")) {
            return writeError(exchange, HttpStatus.UNAUTHORIZED, 401, "请先登录后再访问");
        }
        JwtPayload payload;
        try {
            payload = jwtUtils.parse(auth.substring(7).trim());
        } catch (JwtException | IllegalArgumentException ex) {
            return writeError(exchange, HttpStatus.UNAUTHORIZED, 401, "登录已过期，请重新登录");
        }

        if (isAdminPath(path) && !"ADMIN".equals(payload.role())) {
            return writeError(exchange, HttpStatus.FORBIDDEN, 403, "该操作仅限平台管理员");
        }
        if (path.startsWith("/api/care/staff/") && !"STAFF".equals(payload.role())) {
            return writeError(exchange, HttpStatus.FORBIDDEN, 403, "该页面仅限康护服务人员");
        }

        return redisService.isTokenRejected(payload)
                .flatMap(rejected -> {
                    if (Boolean.TRUE.equals(rejected)) {
                        return writeError(exchange, HttpStatus.UNAUTHORIZED, 401, "登录已失效，请重新登录");
                    }
                    return forward(exchange, chain, request, payload);
                });
    }

    private Mono<Void> forward(ServerWebExchange exchange, GatewayFilterChain chain,
                               ServerHttpRequest request, JwtPayload payload) {
        ServerHttpRequest mutated = request.mutate().headers(headers -> {
            headers.remove("X-User-Id");
            headers.remove("X-User-Role");
            headers.set("X-User-Id", String.valueOf(payload.userId()));
            headers.set("X-User-Role", payload.role());
        }).build();
        return chain.filter(exchange.mutate().request(mutated).build());
    }

    private boolean isPublic(String path, HttpMethod method) {
        if (path.equals("/api/auth/login") || path.equals("/api/auth/register")) {
            return true;
        }
        if (!HttpMethod.GET.equals(method)) {
            return false;
        }
        return PUBLIC_GET.stream().anyMatch(p -> p.matcher(path).matches());
    }

    private boolean isAdminPath(String path) {
        return path.startsWith("/api/auth/admin/")
                || path.startsWith("/api/catalog/admin/")
                || path.startsWith("/api/trade/admin/")
                || path.startsWith("/api/care/admin/")
                || path.equals("/api/admin/dashboard");
    }

    private Mono<Void> writeError(ServerWebExchange exchange, HttpStatus status, int code, String message) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(status);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        try {
            byte[] bytes = objectMapper.writeValueAsString(R.error(code, message)).getBytes(StandardCharsets.UTF_8);
            DataBuffer buffer = response.bufferFactory().wrap(bytes);
            return response.writeWith(Mono.just(buffer));
        } catch (Exception ex) {
            return response.setComplete();
        }
    }

    @Override
    public int getOrder() {
        return -100;
    }
}
