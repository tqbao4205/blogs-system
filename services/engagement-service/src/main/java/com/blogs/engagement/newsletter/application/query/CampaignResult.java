package com.blogs.engagement.newsletter.application.query;

import com.blogs.engagement.newsletter.domain.model.CampaignStatus;
import com.blogs.engagement.newsletter.domain.model.NewsletterCampaign;

import java.time.Instant;
import java.util.UUID;

/**
 * DTO kết quả trả về từ tầng Application cho một chiến dịch Newsletter.
 */
public record CampaignResult(
        UUID id,
        UUID postId,
        String subject,
        CampaignStatus status,
        int sentCount,
        int failedCount,
        Instant createdAt,
        Instant sentAt
) {
    /**
     * Chuyển đổi từ domain model NewsletterCampaign sang CampaignResult.
     */
    public static CampaignResult from(NewsletterCampaign campaign) {
        return new CampaignResult(
                campaign.getId(),
                campaign.getPostId(),
                campaign.getSubject(),
                campaign.getStatus(),
                campaign.getSentCount(),
                campaign.getFailedCount(),
                campaign.getCreatedAt(),
                campaign.getSentAt()
        );
    }
}
