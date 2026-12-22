package com.blogs.common.redis;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TokenDenylistServiceTest {

    @Mock
    private StringRedisTemplate redisTemplate;

    @Mock
    private ValueOperations<String, String> valueOperations;

    private TokenDenylistService service;

    @BeforeEach
    void setUp() {
        service = new TokenDenylistService(redisTemplate, new CacheProtectionProperties());
    }

    @Test
    void deniesValidJtiWithPositiveTtl() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);

        service.deny("jti-123", Duration.ofMinutes(5));

        verify(valueOperations).set("blogs:jwt:denylist:jti-123", "revoked", Duration.ofMinutes(5));
    }

    @Test
    void ignoresBlankOrExpiredToken() {
        service.deny("", Duration.ofMinutes(5));
        service.deny("jti-123", Duration.ZERO);
        service.deny("jti-123", Duration.ofSeconds(-1));

        verifyNoInteractions(redisTemplate);
    }

    @Test
    void returnsTrueWhenJtiExistsInRedis() {
        when(redisTemplate.hasKey("blogs:jwt:denylist:jti-123")).thenReturn(true);

        assertThat(service.isDenied("jti-123")).isTrue();
        assertThat(service.isDenied(" ")).isFalse();
    }
}
