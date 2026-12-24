package com.blogs.identity.shared.domain.event;

import java.time.Instant;
import java.util.UUID;

public record ProfileUpdatedEvent(
        UUID eventId,
        UUID userId,
        String displayName,
        String avatarUrl,
        Instant occurredAt
) implements DomainEvent {
    @Override
    public String eventType() {
        return "PROFILE_UPDATED";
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
