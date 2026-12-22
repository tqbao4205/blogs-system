package com.blogs.common.redis;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;

import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DistributedLockServiceTest {

    @Mock
    private RedissonClient redissonClient;
    @Mock
    private RLock rLock;

    private DistributedLockService service;

    @BeforeEach
    void setUp() {
        service = new DistributedLockService(redissonClient, new CacheProtectionProperties());
        when(redissonClient.getLock("blogs:lock:order:1")).thenReturn(rLock);
    }

    @Test
    void executesActionAndUnlocksWhenAcquired() throws Exception {
        when(rLock.tryLock(3, 10, TimeUnit.SECONDS)).thenReturn(true);
        when(rLock.isHeldByCurrentThread()).thenReturn(true);

        String result = service.executeWithLock("order:1", () -> "ok");

        assertThat(result).isEqualTo("ok");
        verify(rLock).unlock();
    }

    @Test
    void throwsWhenLockNotAcquired() throws Exception {
        when(rLock.tryLock(3, 10, TimeUnit.SECONDS)).thenReturn(false);

        assertThatThrownBy(() -> service.executeWithLock("order:1", () -> "ok"))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void handlesInterruptedException() throws Exception {
        when(rLock.tryLock(3, 10, TimeUnit.SECONDS)).thenThrow(new InterruptedException("boom"));

        assertThatThrownBy(() -> service.executeWithLock("order:1", () -> "ok"))
                .isInstanceOf(IllegalStateException.class);
        assertThat(Thread.interrupted()).isTrue();
    }
}
