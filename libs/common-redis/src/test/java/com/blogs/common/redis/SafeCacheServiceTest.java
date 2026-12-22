package com.blogs.common.redis;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.time.Duration;
import java.util.Optional;
import java.util.function.Supplier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SafeCacheServiceTest {

    @Mock
    private StringRedisTemplate redisTemplate;

    @Mock
    private ValueOperations<String, String> valueOperations;

    @Mock
    private DistributedLockService distributedLockService;

    private SafeCacheService safeCacheService;

    @BeforeEach
    void setUp() {
        CacheProtectionProperties properties = new CacheProtectionProperties();
        safeCacheService = new SafeCacheService(redisTemplate, distributedLockService, new ObjectMapper(), properties);
    }

    @Test
    void returnsCachedValueWithoutLock() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get("blogs:user:1")).thenReturn("\"alice\"");

        Optional<String> result = safeCacheService.getOrLoad("user:1", String.class, Duration.ofMinutes(5), () -> "bob");

        assertThat(result).contains("alice");
        verify(distributedLockService, never()).executeWithLock(anyString(), any());
    }

    @Test
    void returnsEmptyWhenNullSentinelCached() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get("blogs:user:999")).thenReturn("__NULL__");

        Optional<String> result = safeCacheService.getOrLoad("user:999", String.class, Duration.ofMinutes(5), () -> "bob");

        assertThat(result).isEmpty();
        verify(distributedLockService, never()).executeWithLock(anyString(), any());
    }

    @Test
    void cachesNullSentinelWhenLoaderReturnsNull() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get("blogs:user:999")).thenReturn(null);
        when(distributedLockService.executeWithLock(eq("cache:user:999"), any())).thenAnswer(inv -> {
            Supplier<Optional<String>> action = inv.getArgument(1);
            return action.get();
        });

        Optional<String> result = safeCacheService.getOrLoad("user:999", String.class, Duration.ofMinutes(5), () -> null);

        assertThat(result).isEmpty();
        verify(valueOperations).set("blogs:user:999", "__NULL__", Duration.ofSeconds(60));
    }

    @Test
    void loadsAndCachesValueWithJitterOnCacheMiss() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get("blogs:user:1")).thenReturn(null);
        when(distributedLockService.executeWithLock(eq("cache:user:1"), any())).thenAnswer(inv -> {
            Supplier<Optional<String>> action = inv.getArgument(1);
            return action.get();
        });

        Optional<String> result = safeCacheService.getOrLoad("user:1", String.class, Duration.ofMinutes(5), () -> "alice");

        assertThat(result).contains("alice");
        verify(valueOperations).set(eq("blogs:user:1"), eq("\"alice\""), any(Duration.class));
    }

    @Test
    void evictsPrefixedKey() {
        safeCacheService.evict("user:1");
        verify(redisTemplate).delete("blogs:user:1");
    }
}
