package com.blogs.common.outbox;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@RequiredArgsConstructor
public class OutboxService {

    private final SpringDataOutboxEventRepository outboxRepository;
    private final ObjectMapper objectMapper;

    public void saveEvent(
            UUID eventId,
            String aggregateType,
            UUID aggregateId,
            String eventType,
            Object eventPayload,
            Instant occurredAt
    ) {
        try {
            String payload = objectMapper.writeValueAsString(eventPayload);
            outboxRepository.save(new OutboxEventJpaEntity(
                    eventId,
                    aggregateType,
                    aggregateId,
                    eventType,
                    payload,
                    "PENDING",
                    0,
                    occurredAt,
                    null
            ));
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Failed to serialize outbox event: " + eventType, e);
        }
    }
}
