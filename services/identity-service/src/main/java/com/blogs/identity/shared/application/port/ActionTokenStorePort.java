package com.blogs.identity.shared.application.port;

import java.time.Duration;
import java.util.Optional;
import java.util.UUID;

public interface ActionTokenStorePort {
    String issueToken(String purpose, UUID userId, Duration ttl);

    Optional<UUID> consumeToken(String purpose, String rawToken);
}
