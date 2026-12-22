package com.blogs.common.outbox;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "app.outbox")
public class OutboxProperties {
    private String topic = "identity.user-events";
    private long relayFixedDelayMs = 3000;
    private int maxRetries = 5;
}
