package com.blogs.engagement.newsletter.infrastructure.persistence.mapper;

import com.blogs.engagement.newsletter.domain.model.NewsletterCampaign;
import com.blogs.engagement.newsletter.domain.model.NewsletterSubscriber;
import com.blogs.engagement.newsletter.infrastructure.persistence.entity.NewsletterCampaignJpaEntity;
import com.blogs.engagement.newsletter.infrastructure.persistence.entity.NewsletterSubscriberJpaEntity;
import org.springframework.stereotype.Component;

/**
 * Mapper chuyển đổi qua lại giữa domain model NewsletterSubscriber và JPA Entity.
 */
@Component
public class NewsletterPersistenceMapper {

    /** Chuyển JPA Entity -> Domain Model. */
    public NewsletterSubscriber toDomain(NewsletterSubscriberJpaEntity entity) {
        return NewsletterSubscriber.reconstitute(
                entity.getId(),
                entity.getEmail(),
                entity.getUserId(),
                entity.getStatus(),
                entity.getConfirmToken(),
                entity.getUnsubToken(),
                entity.getCreatedAt(),
                entity.getConfirmedAt()
        );
    }

    /** Chuyển Domain Model -> JPA Entity. */
    public NewsletterSubscriberJpaEntity toEntity(NewsletterSubscriber subscriber) {
        return new NewsletterSubscriberJpaEntity(
                subscriber.getId(),
                subscriber.getEmail(),
                subscriber.getUserId(),
                subscriber.getStatus(),
                subscriber.getConfirmToken(),
                subscriber.getUnsubToken(),
                subscriber.getCreatedAt(),
                subscriber.getConfirmedAt()
        );
    }

    /** Chuyển Campaign JPA Entity -> Domain Model. */
    public NewsletterCampaign toDomain(NewsletterCampaignJpaEntity entity) {
        return NewsletterCampaign.reconstitute(
                entity.getId(),
                entity.getPostId(),
                entity.getSubject(),
                entity.getStatus(),
                entity.getSentCount(),
                entity.getFailedCount(),
                entity.getCreatedAt(),
                entity.getSentAt()
        );
    }

    /** Chuyển Campaign Domain Model -> JPA Entity. */
    public NewsletterCampaignJpaEntity toEntity(NewsletterCampaign campaign) {
        return new NewsletterCampaignJpaEntity(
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
