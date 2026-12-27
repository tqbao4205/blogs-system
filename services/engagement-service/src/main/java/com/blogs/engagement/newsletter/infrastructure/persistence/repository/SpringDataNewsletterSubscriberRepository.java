package com.blogs.engagement.newsletter.infrastructure.persistence.repository;

import com.blogs.engagement.newsletter.domain.model.SubscriberStatus;
import com.blogs.engagement.newsletter.infrastructure.persistence.entity.NewsletterSubscriberJpaEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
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

    /** Admin: lấy toàn bộ subscribers, mới nhất trước (UC-66). */
    List<NewsletterSubscriberJpaEntity> findAllByOrderByCreatedAtDesc();

    /** Admin: lọc subscribers theo trạng thái, mới nhất trước (UC-66). */
    List<NewsletterSubscriberJpaEntity> findByStatusOrderByCreatedAtDesc(SubscriberStatus status);

    /** Lấy từng lô subscriber theo trạng thái và phân trang (UC-72). */
    List<NewsletterSubscriberJpaEntity> findByStatusOrderByCreatedAtAsc(SubscriberStatus status, Pageable pageable);
}
