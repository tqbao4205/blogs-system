package com.blogs.identity.shared.infrastructure.messaging;

import com.blogs.common.outbox.OutboxService;
import com.blogs.identity.shared.application.port.DomainEventPublisherPort;
import com.blogs.identity.shared.domain.event.DomainEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OutboxEventPublisherAdapter implements DomainEventPublisherPort {

    private final OutboxService outboxService;

    @Override
    public void publish(DomainEvent event) {
        outboxService.saveEvent(
                event.eventId(),
                event.aggregateType(),
                event.aggregateId(),
                event.eventType(),
                event,
                event.occurredAt()
        );
    }
}
