package com.blogs.identity.shared.domain.event;

import java.time.Instant;
import java.util.UUID;

public record MemberSuspendedEvent(
        UUID eventId,
        UUID userId,
        String email,
        String displayName,
        Instant occurredAt
) implements DomainEvent {
    @Override
    public String eventType() {
        return "MEMBER_SUSPENDED";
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
