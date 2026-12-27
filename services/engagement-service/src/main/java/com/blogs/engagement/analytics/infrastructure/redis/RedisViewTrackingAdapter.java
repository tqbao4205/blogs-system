package com.blogs.engagement.analytics.infrastructure.redis;

import com.blogs.engagement.analytics.application.port.ViewTrackingPort;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Adapter Redis cho UC-70: chống spam F5 (SET NX EX 30m) và đếm đệm lượt xem theo ngày (Hash).
 */
@Component
@RequiredArgsConstructor
public class RedisViewTrackingAdapter implements ViewTrackingPort {

    private static final String DEDUP_PREFIX = "view:dedup:";
    private static final String BUFFER_PREFIX = "view:buffer:";

    private final StringRedisTemplate redisTemplate;

    @Override
    public boolean tryAcquireDedup(UUID postId, String viewerHash, Duration ttl) {
        String key = DEDUP_PREFIX + postId + ":" + viewerHash;
        Boolean acquired = redisTemplate.opsForValue().setIfAbsent(key, "1", ttl);
        return Boolean.TRUE.equals(acquired);
    }

    @Override
    public void incrementDailyBuffer(LocalDate date, UUID postId) {
        redisTemplate.opsForHash().increment(bufferKey(date), postId.toString(), 1L);
    }

    @Override
    public Map<UUID, Long> drainDailyBuffer(LocalDate date) {
        String key = bufferKey(date);
        if (!Boolean.TRUE.equals(redisTemplate.hasKey(key))) {
            return Map.of();
        }
        String processingKey = key + ":flushing:" + UUID.randomUUID();
        try {
            redisTemplate.rename(key, processingKey);
        } catch (Exception e) {
            return Map.of();
        }
        try {
            return parseEntries(redisTemplate.opsForHash().entries(processingKey));
        } finally {
            redisTemplate.delete(processingKey);
        }
    }

    @Override
    public Map<UUID, Long> peekDailyBuffer(LocalDate date) {
        try {
            return parseEntries(redisTemplate.opsForHash().entries(bufferKey(date)));
        } catch (Exception e) {
            return Map.of();
        }
    }

    private static String bufferKey(LocalDate date) {
        return BUFFER_PREFIX + date;
    }

    private static Map<UUID, Long> parseEntries(Map<Object, Object> raw) {
        if (raw == null || raw.isEmpty()) {
            return Map.of();
        }
        Map<UUID, Long> result = new HashMap<>();
        raw.forEach((k, v) -> {
            try {
                result.put(UUID.fromString(String.valueOf(k)), Long.parseLong(String.valueOf(v)));
            } catch (IllegalArgumentException ignored) {
                // Bỏ qua entry hỏng nếu có
            }
        });
        return result;
    }
}
