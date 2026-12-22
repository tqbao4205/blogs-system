package com.blogs.common.redis;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "app.redis")
public class CacheProtectionProperties {
    private String keyPrefix = "blogs:";
    private long nullValueTtlSeconds = 60;
    private int ttlJitterPercent = 15;
    private long lockWaitSeconds = 3;
    private long lockLeaseSeconds = 10;
}
