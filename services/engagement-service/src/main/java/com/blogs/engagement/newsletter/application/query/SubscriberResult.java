package com.blogs.engagement.newsletter.application.query;

import com.blogs.engagement.newsletter.domain.model.NewsletterSubscriber;
import com.blogs.engagement.newsletter.domain.model.SubscriberStatus;

import java.time.Instant;
import java.util.UUID;

/**
 * DTO kết quả trả về từ tầng Application cho một subscriber.
 */
public record SubscriberResult(
        UUID id,
        String email,
        SubscriberStatus status,
        Instant createdAt,
        Instant confirmedAt
) {
    /**
     * Chuyển đổi từ domain model NewsletterSubscriber sang SubscriberResult (ẩn token nội bộ).
     */
    public static SubscriberResult from(NewsletterSubscriber subscriber) {
        return new SubscriberResult(
                subscriber.getId(),
                subscriber.getEmail(),
                subscriber.getStatus(),
                subscriber.getCreatedAt(),
                subscriber.getConfirmedAt()
        );
    }
}
