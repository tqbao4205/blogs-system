package com.blogs.identity.application.port;

import com.blogs.identity.domain.event.DomainEvent;

public interface DomainEventPublisherPort {
    void publish(DomainEvent event);
}
