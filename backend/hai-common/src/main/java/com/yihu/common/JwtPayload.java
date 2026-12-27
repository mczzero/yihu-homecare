package com.yihu.common;

import java.time.Instant;

public record JwtPayload(Long userId, String username, String role, String jti, long issuedAtMillis, Instant expiresAt) {
}
