package com.blogs.identity.shared.domain.model;

import java.time.Instant;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public record AuditLog(
        UUID id,
        UUID actorId,
        String action,
        String ipAddress,
        String userAgent,
        Map<String, Object> metadata,
        Instant createdAt
) {
    public AuditLog {
        Objects.requireNonNull(id, "id must not be null");
        Objects.requireNonNull(action, "action must not be null");
        Objects.requireNonNull(createdAt, "createdAt must not be null");
        metadata = metadata == null ? Map.of() : Map.copyOf(metadata);
    }

    public static AuditLog create(
            UUID actorId,
            String action,
            String ipAddress,
            String userAgent,
            Map<String, Object> metadata,
            Instant now
    ) {
        return new AuditLog(UUID.randomUUID(), actorId, action, ipAddress, userAgent, metadata, now);
    }
}
