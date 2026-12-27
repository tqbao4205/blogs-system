package com.blogs.engagement.newsletter.infrastructure.persistence.repository;

import com.blogs.engagement.newsletter.infrastructure.persistence.entity.NewsletterCampaignJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

/**
 * Spring Data JPA repository cho bảng newsletter_campaigns.
 */
public interface SpringDataNewsletterCampaignRepository extends JpaRepository<NewsletterCampaignJpaEntity, UUID> {

    /** Lấy danh sách campaign mới nhất trước (UC-67). */
    List<NewsletterCampaignJpaEntity> findAllByOrderByCreatedAtDesc();
}
