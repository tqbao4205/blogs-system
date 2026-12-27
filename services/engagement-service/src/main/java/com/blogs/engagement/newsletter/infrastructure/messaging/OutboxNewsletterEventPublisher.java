package com.blogs.engagement.newsletter.infrastructure.messaging;

import com.blogs.common.outbox.OutboxService;
import com.blogs.engagement.newsletter.application.port.NewsletterEventPublisher;
import com.blogs.engagement.newsletter.domain.model.NewsletterSubscriber;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * Adapter phát sự kiện newsletter qua Transactional Outbox (common-outbox -> Kafka).
 */
@Component
@RequiredArgsConstructor
public class OutboxNewsletterEventPublisher implements NewsletterEventPublisher {

    private final OutboxService outboxService;

    /**
     * Ghi event NEWSLETTER_CONFIRM_REQUESTED vào bảng outbox_events cùng transaction đăng ký.
     */
    @Override
    public void publishConfirmRequested(NewsletterSubscriber subscriber) {
        Instant now = Instant.now();
        UUID eventId = UUID.randomUUID();
        Map<String, Object> payload = Map.of(
                "eventId", eventId.toString(),
                "subscriberId", subscriber.getId().toString(),
                "email", subscriber.getEmail(),
                "confirmToken", subscriber.getConfirmToken(),
                "occurredAt", now.toString()
        );
        outboxService.saveEvent(
                eventId,
                "NEWSLETTER_SUBSCRIBER",
                subscriber.getId(),
                "NEWSLETTER_CONFIRM_REQUESTED",
                payload,
                now
        );
    }
}
