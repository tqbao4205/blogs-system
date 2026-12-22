package com.blogs.identity.domain.event;

import java.time.Instant;
import java.util.UUID;

public interface DomainEvent {
    UUID eventId();
    String eventType();
    String aggregateType();
    UUID aggregateId();
    Instant occurredAt();
}
