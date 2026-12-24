package com.blogs.identity.shared.application.port;

import com.blogs.identity.shared.domain.event.DomainEvent;

public interface DomainEventPublisherPort {
    void publish(DomainEvent event);
}
