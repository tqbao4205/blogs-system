package com.blogs.identity.infrastructure.messaging;

import com.blogs.identity.application.port.DomainEventPublisherPort;
import com.blogs.identity.domain.event.DomainEvent;
import com.blogs.identity.infrastructure.messaging.entity.OutboxEventJpaEntity;
import com.blogs.identity.infrastructure.messaging.repository.SpringDataOutboxEventRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OutboxEventPublisherAdapter implements DomainEventPublisherPort {

    private final SpringDataOutboxEventRepository outboxRepository;
    private final ObjectMapper objectMapper;

    @Override
    public void publish(DomainEvent event) {
        try {
            String payload = objectMapper.writeValueAsString(event);
            outboxRepository.save(new OutboxEventJpaEntity(
                    event.eventId(),
                    event.aggregateType(),
                    event.aggregateId(),
                    event.eventType(),
                    payload,
                    "PENDING",
                    0,
                    event.occurredAt(),
                    null
            ));
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Failed to serialize domain event: " + event.eventType(), e);
        }
    }
}
