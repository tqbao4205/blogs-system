package com.blogs.engagement.newsletter.interfaces.rest.dto;

import com.blogs.engagement.newsletter.application.query.SubscriberResult;
import com.blogs.engagement.newsletter.domain.model.SubscriberStatus;

import java.time.Instant;
import java.util.UUID;

/**
 * DTO phản hồi REST API cho thông tin subscriber.
 */
public record SubscriberResponse(
        UUID id,
        String email,
        SubscriberStatus status,
        Instant createdAt,
        Instant confirmedAt
) {
    /**
     * Chuyển đổi từ SubscriberResult sang SubscriberResponse.
     */
    public static SubscriberResponse from(SubscriberResult result) {
        return new SubscriberResponse(
                result.id(),
                result.email(),
                result.status(),
                result.createdAt(),
                result.confirmedAt()
        );
    }
}
