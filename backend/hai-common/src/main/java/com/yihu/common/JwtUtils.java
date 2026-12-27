package com.yihu.common;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

/**
 * 轻量 JWT 工具，仅网关签发与校验，下游服务信任网关写入的用户请求头。
 */
public class JwtUtils {
    private final SecretKey key;
    private final long ttlSeconds;
    private final String issuer;

    public JwtUtils(String secret, long ttlSeconds, String issuer) {
        if (secret == null || secret.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalArgumentException("JWT 密钥长度至少需要 32 字节");
        }
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.ttlSeconds = ttlSeconds;
        this.issuer = issuer;
    }

    public String generate(Long userId, String username, String role) {
        Date now = new Date();
        return Jwts.builder()
                .issuer(issuer)
                .subject(String.valueOf(userId))
                .id(UUID.randomUUID().toString())
                .claim("username", username)
                .claim("role", role)
                .claim("iatMs", now.getTime())
                .issuedAt(now)
                .expiration(new Date(now.getTime() + ttlSeconds * 1000L))
                .signWith(key)
                .compact();
    }

    public JwtPayload parse(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(key)
                .requireIssuer(issuer)
                .build()
                .parseSignedClaims(token)
                .getPayload();
        Number issuedAtMsClaim = claims.get("iatMs", Number.class);
        long issuedAtMs = issuedAtMsClaim != null
                ? issuedAtMsClaim.longValue()
                : (claims.getIssuedAt() != null ? claims.getIssuedAt().getTime() : 0L);
        return new JwtPayload(
                Long.valueOf(claims.getSubject()),
                claims.get("username", String.class),
                claims.get("role", String.class),
                claims.getId(),
                issuedAtMs,
                claims.getExpiration() != null ? claims.getExpiration().toInstant() : Instant.EPOCH
        );
    }
}
