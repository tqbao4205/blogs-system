package com.blogs.engagement.newsletter.infrastructure.messaging;

import com.blogs.common.outbox.OutboxService;
import com.blogs.engagement.newsletter.application.port.NewsletterEventPublisher;
import com.blogs.engagement.newsletter.domain.model.NewsletterCampaign;
import com.blogs.engagement.newsletter.domain.model.NewsletterSubscriber;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.HashMap;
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

    /**
     * Ghi event NEWSLETTER_DELIVERY_REQUESTED vào bảng outbox_events cho từng subscriber ACTIVE (UC-72).
     */
    @Override
    public void publishDeliveryRequested(
            NewsletterCampaign campaign,
            NewsletterSubscriber subscriber,
            String postSlug,
            String excerpt
    ) {
        Instant now = Instant.now();
        UUID eventId = UUID.randomUUID();
        Map<String, Object> payload = new HashMap<>();
        payload.put("eventId", eventId.toString());
        payload.put("campaignId", campaign.getId().toString());
        payload.put("subscriberId", subscriber.getId().toString());
        payload.put("email", subscriber.getEmail());
        payload.put("subject", campaign.getSubject());
        payload.put("postId", campaign.getPostId() != null ? campaign.getPostId().toString() : null);
        payload.put("postSlug", postSlug);
        payload.put("excerpt", excerpt);
        payload.put("unsubToken", subscriber.getUnsubToken());
        payload.put("occurredAt", now.toString());

        outboxService.saveEvent(
                eventId,
                "NEWSLETTER_CAMPAIGN",
                campaign.getId(),
                "NEWSLETTER_DELIVERY_REQUESTED",
                payload,
                now
        );
    }
}
