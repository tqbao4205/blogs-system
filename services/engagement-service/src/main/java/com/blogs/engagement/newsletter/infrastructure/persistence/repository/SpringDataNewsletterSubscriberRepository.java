package com.blogs.engagement.newsletter.infrastructure.persistence.repository;

import com.blogs.engagement.newsletter.infrastructure.persistence.entity.NewsletterSubscriberJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

/**
 * Spring Data JPA repository cho bảng newsletter_subscribers.
 */
public interface SpringDataNewsletterSubscriberRepository extends JpaRepository<NewsletterSubscriberJpaEntity, UUID> {

    /** Tìm subscriber theo địa chỉ email. */
    Optional<NewsletterSubscriberJpaEntity> findByEmail(String email);

    /** Tìm subscriber theo confirm_token. */
    Optional<NewsletterSubscriberJpaEntity> findByConfirmToken(String confirmToken);

    /** Tìm subscriber theo unsub_token. */
    Optional<NewsletterSubscriberJpaEntity> findByUnsubToken(String unsubToken);
}
