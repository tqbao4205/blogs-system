package com.blogs.identity.shared.domain.event;

import java.time.Instant;
import java.util.UUID;

public record UserRegisteredEvent(
        UUID eventId,
        UUID userId,
        String email,
        String displayName,
        String role,
        Instant occurredAt
) implements DomainEvent {
    @Override
    public String eventType() {
        return "USER_REGISTERED";
    }

    @Override
    public String aggregateType() {
        return "USER";
    }

    @Override
    public UUID aggregateId() {
        return userId;
    }
}
