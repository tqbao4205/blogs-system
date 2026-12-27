package com.blogs.engagement.newsletter.infrastructure.persistence.entity;

import com.blogs.engagement.newsletter.domain.model.CampaignStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

/**
 * JPA Entity ánh xạ với bảng newsletter_campaigns trong engagement_db.
 */
@Entity
@Table(name = "newsletter_campaigns")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class NewsletterCampaignJpaEntity {

    /** Khóa chính định danh campaign. */
    @Id
    @Column(name = "id", nullable = false)
    private UUID id;

    /** ID bài viết gắn với bản tin (có thể null). */
    @Column(name = "post_id")
    private UUID postId;

    /** Tiêu đề email bản tin. */
    @Column(name = "subject", nullable = false, length = 255)
    private String subject;

    /** Trạng thái chiến dịch: DRAFT | SENDING | SENT | FAILED. */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private CampaignStatus status;

    /** Tổng số email đã xếp hàng gửi thành công. */
    @Column(name = "sent_count", nullable = false)
    private int sentCount;

    /** Tổng số email gửi lỗi. */
    @Column(name = "failed_count", nullable = false)
    private int failedCount;

    /** Thời điểm tạo campaign. */
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    /** Thời điểm hoàn tất gửi campaign. */
    @Column(name = "sent_at")
    private Instant sentAt;
}
