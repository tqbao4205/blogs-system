package com.blogs.common.redis;

import lombok.RequiredArgsConstructor;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;

import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

@RequiredArgsConstructor
public class DistributedLockService {

    private final RedissonClient redissonClient;
    private final CacheProtectionProperties properties;

    public <T> T executeWithLock(String lockKey, Supplier<T> action) {
        return executeWithLock(
                lockKey,
                properties.getLockWaitSeconds(),
                properties.getLockLeaseSeconds(),
                TimeUnit.SECONDS,
                action
        );
    }

    public <T> T executeWithLock(
            String lockKey,
            long waitTime,
            long leaseTime,
            TimeUnit unit,
            Supplier<T> action
    ) {
        RLock lock = redissonClient.getLock(properties.getKeyPrefix() + "lock:" + lockKey);
        boolean acquired = false;
        try {
            acquired = lock.tryLock(waitTime, leaseTime, unit);
            if (!acquired) {
                throw new IllegalStateException("Could not acquire distributed lock for key: " + lockKey);
            }
            return action.get();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while acquiring lock for key: " + lockKey, e);
        } finally {
            if (acquired && lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }
}
