package com.blogs.common.redis;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.time.Duration;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Supplier;

@Slf4j
@RequiredArgsConstructor
public class SafeCacheService {

    private static final String NULL_SENTINEL = "__NULL__";

    private final StringRedisTemplate redisTemplate;
    private final DistributedLockService distributedLockService;
    private final ObjectMapper objectMapper;
    private final CacheProtectionProperties properties;

    public <T> Optional<T> getOrLoad(String key, Class<T> type, Duration ttl, Supplier<T> loader) {
        String fullKey = properties.getKeyPrefix() + key;

        Optional<T> cached = readFromCache(fullKey, type);
        if (cached != null) {
            return cached;
        }

        // Prevent cache stampede using Redisson distributed lock + double-check
        return distributedLockService.executeWithLock("cache:" + key, () -> {
            Optional<T> doubleChecked = readFromCache(fullKey, type);
            if (doubleChecked != null) {
                return doubleChecked;
            }

            T loaded = loader.get();
            if (loaded == null) {
                // Prevent cache penetration by caching null sentinel with short TTL
                redisTemplate.opsForValue().set(
                        fullKey,
                        NULL_SENTINEL,
                        Duration.ofSeconds(properties.getNullValueTtlSeconds())
                );
                return Optional.empty();
            }

            writeToCache(fullKey, loaded, ttl);
            return Optional.of(loaded);
        });
    }

    public void evict(String key) {
        redisTemplate.delete(properties.getKeyPrefix() + key);
    }

    private <T> Optional<T> readFromCache(String fullKey, Class<T> type) {
        String raw = redisTemplate.opsForValue().get(fullKey);
        if (raw == null) {
            return null;
        }
        if (NULL_SENTINEL.equals(raw)) {
            return Optional.empty();
        }
        try {
            return Optional.of(objectMapper.readValue(raw, type));
        } catch (JsonProcessingException e) {
            log.warn("Failed to deserialize cache key={}, evicting", fullKey, e);
            redisTemplate.delete(fullKey);
            return null;
        }
    }

    private void writeToCache(String fullKey, Object value, Duration baseTtl) {
        try {
            String json = objectMapper.writeValueAsString(value);
            redisTemplate.opsForValue().set(fullKey, json, applyJitter(baseTtl));
        } catch (JsonProcessingException e) {
            log.warn("Failed to serialize value for cache key={}", fullKey, e);
        }
    }

    // Prevent cache avalanche by spreading expiration times with random jitter
    private Duration applyJitter(Duration baseTtl) {
        long seconds = baseTtl.toSeconds();
        int jitterPercent = properties.getTtlJitterPercent();
        if (seconds <= 1 || jitterPercent <= 0) {
            return baseTtl;
        }
        long maxJitter = Math.max(1, (seconds * jitterPercent) / 100);
        long jitter = ThreadLocalRandom.current().nextLong(-maxJitter, maxJitter + 1);
        return Duration.ofSeconds(Math.max(1, seconds + jitter));
    }
}
