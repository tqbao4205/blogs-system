package com.blogs.common.redis;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.redisson.api.RedissonClient;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.data.redis.core.StringRedisTemplate;

@AutoConfiguration
@ConditionalOnClass({StringRedisTemplate.class, RedissonClient.class})
@EnableConfigurationProperties(CacheProtectionProperties.class)
public class CommonRedisAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public DistributedLockService distributedLockService(
            RedissonClient redissonClient,
            CacheProtectionProperties properties
    ) {
        return new DistributedLockService(redissonClient, properties);
    }

    @Bean
    @ConditionalOnMissingBean
    public SafeCacheService safeCacheService(
            StringRedisTemplate redisTemplate,
            DistributedLockService distributedLockService,
            ObjectMapper objectMapper,
            CacheProtectionProperties properties
    ) {
        return new SafeCacheService(redisTemplate, distributedLockService, objectMapper, properties);
    }

    @Bean
    @ConditionalOnMissingBean
    public TokenDenylistService tokenDenylistService(
            StringRedisTemplate redisTemplate,
            CacheProtectionProperties properties
    ) {
        return new TokenDenylistService(redisTemplate, properties);
    }
}
