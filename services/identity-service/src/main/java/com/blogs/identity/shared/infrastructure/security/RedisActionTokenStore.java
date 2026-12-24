package com.blogs.identity.shared.infrastructure.security;

import com.blogs.identity.shared.application.port.ActionTokenStorePort;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class RedisActionTokenStore implements ActionTokenStorePort {

    private static final String KEY_PREFIX = "blogs:token:";
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final StringRedisTemplate redisTemplate;

    @Override
    public String issueToken(String purpose, UUID userId, Duration ttl) {
        byte[] randomBytes = new byte[32];
        SECURE_RANDOM.nextBytes(randomBytes);
        String rawToken = Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);
        String key = buildKey(purpose, rawToken);
        redisTemplate.opsForValue().set(key, userId.toString(), ttl);
        return rawToken;
    }

    @Override
    public Optional<UUID> consumeToken(String purpose, String rawToken) {
        if (rawToken == null || rawToken.isBlank()) {
            return Optional.empty();
        }
        String key = buildKey(purpose, rawToken);
        String userId = redisTemplate.opsForValue().getAndDelete(key);
        return userId == null ? Optional.empty() : Optional.of(UUID.fromString(userId));
    }

    private String buildKey(String purpose, String rawToken) {
        return KEY_PREFIX + purpose + ":" + sha256(rawToken);
    }

    private String sha256(String rawToken) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(rawToken.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 algorithm not available", e);
        }
    }
}
