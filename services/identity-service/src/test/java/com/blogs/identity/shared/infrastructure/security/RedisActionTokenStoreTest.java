package com.blogs.identity.shared.infrastructure.security;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.time.Duration;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RedisActionTokenStoreTest {

    @Mock private StringRedisTemplate redisTemplate;
    @Mock private ValueOperations<String, String> valueOperations;

    @Test
    void issuesHashedTokenAndConsumesAtomically() {
        RedisActionTokenStore store = new RedisActionTokenStore(redisTemplate);
        UUID userId = UUID.randomUUID();
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);

        String rawToken = store.issueToken("reset", userId, Duration.ofMinutes(30));

        ArgumentCaptor<String> keyCaptor = ArgumentCaptor.forClass(String.class);
        verify(valueOperations).set(keyCaptor.capture(), eq(userId.toString()), eq(Duration.ofMinutes(30)));
        assertThat(keyCaptor.getValue()).startsWith("blogs:token:reset:").doesNotContain(rawToken);

        when(valueOperations.getAndDelete(keyCaptor.getValue())).thenReturn(userId.toString());
        Optional<UUID> consumed = store.consumeToken("reset", rawToken);
        assertThat(consumed).contains(userId);
        assertThat(store.consumeToken("reset", " ")).isEmpty();
    }
}
