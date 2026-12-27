package com.blogs.engagement.newsletter.interfaces.rest.dto;

import com.blogs.engagement.newsletter.application.query.CampaignResult;
import com.blogs.engagement.newsletter.domain.model.CampaignStatus;

import java.time.Instant;
import java.util.UUID;

/**
 * DTO phản hồi REST API cho một chiến dịch Newsletter.
 */
public record CampaignResponse(
        UUID id,
        UUID postId,
        String subject,
        CampaignStatus status,
        int sentCount,
        int failedCount,
        Instant createdAt,
        Instant sentAt
) {
    public static CampaignResponse from(CampaignResult result) {
        return new CampaignResponse(
                result.id(),
                result.postId(),
                result.subject(),
                result.status(),
                result.sentCount(),
                result.failedCount(),
                result.createdAt(),
                result.sentAt()
        );
    }
}
