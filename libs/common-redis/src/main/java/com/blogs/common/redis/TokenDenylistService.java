package com.blogs.common.redis;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.time.Duration;

@RequiredArgsConstructor
public class TokenDenylistService {

    private static final String DENY_VALUE = "revoked";

    private final StringRedisTemplate redisTemplate;
    private final CacheProtectionProperties properties;

    public void deny(String jti, Duration remainingTtl) {
        if (jti == null || jti.isBlank() || remainingTtl == null || remainingTtl.isNegative() || remainingTtl.isZero()) {
            return;
        }
        redisTemplate.opsForValue().set(key(jti), DENY_VALUE, remainingTtl);
    }

    public boolean isDenied(String jti) {
        if (jti == null || jti.isBlank()) {
            return false;
        }
        return Boolean.TRUE.equals(redisTemplate.hasKey(key(jti)));
    }

    private String key(String jti) {
        return properties.getKeyPrefix() + "jwt:denylist:" + jti;
    }
}
