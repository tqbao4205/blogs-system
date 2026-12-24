package com.blogs.identity.shared.domain.event;

import java.time.Instant;
import java.util.UUID;

public record VerificationEmailRequestedEvent(
        UUID eventId,
        UUID userId,
        String email,
        String displayName,
        String verificationToken,
        Instant occurredAt
) implements DomainEvent {
    @Override
    public String eventType() {
        return "VERIFICATION_EMAIL_REQUESTED";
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
