package com.blogs.common.outbox;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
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
            ObjectNode node = objectMapper.valueToTree(eventPayload);
            node.put("eventType", eventType);
            String payload = objectMapper.writeValueAsString(node);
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
        } catch (Exception e) {
            throw new IllegalStateException("Failed to serialize outbox event: " + eventType, e);
        }
    }
}
