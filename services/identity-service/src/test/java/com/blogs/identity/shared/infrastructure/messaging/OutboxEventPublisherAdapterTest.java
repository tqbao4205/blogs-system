package com.blogs.identity.shared.infrastructure.messaging;

import com.blogs.common.outbox.OutboxService;
import com.blogs.identity.shared.domain.event.UserRegisteredEvent;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.UUID;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class OutboxEventPublisherAdapterTest {

    @Mock
    private OutboxService outboxService;

    @InjectMocks
    private OutboxEventPublisherAdapter adapter;

    @Test
    void delegatesDomainEventToOutboxService() {
        UUID eventId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        Instant now = Instant.now();
        UserRegisteredEvent event = new UserRegisteredEvent(eventId, userId, "a@b.com", "Alice", "member", now);

        adapter.publish(event);

        verify(outboxService).saveEvent(eventId, "USER", userId, "USER_REGISTERED", event, now);
    }
}
