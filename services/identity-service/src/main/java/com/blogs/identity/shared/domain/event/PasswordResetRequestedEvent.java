package com.blogs.identity.shared.domain.event;

import java.time.Instant;
import java.util.UUID;

public record PasswordResetRequestedEvent(
        UUID eventId,
        UUID userId,
        String email,
        String displayName,
        String resetToken,
        boolean admin,
        Instant occurredAt
) implements DomainEvent {
    @Override
    public String eventType() {
        return "PASSWORD_RESET_REQUESTED";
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
