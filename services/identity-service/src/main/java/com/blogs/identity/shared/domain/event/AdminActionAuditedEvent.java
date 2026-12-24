package com.blogs.identity.shared.domain.event;

import java.time.Instant;
import java.util.UUID;

public record AdminActionAuditedEvent(
        UUID eventId,
        UUID actorId,
        String action,
        Instant occurredAt
) implements DomainEvent {
    @Override
    public String eventType() {
        return "ADMIN_ACTION_AUDITED";
    }

    @Override
    public String aggregateType() {
        return "USER";
    }

    @Override
    public UUID aggregateId() {
        return actorId;
    }
}
