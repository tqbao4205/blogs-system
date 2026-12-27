package com.blogs.engagement.newsletter.domain.model;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Domain model đại diện cho một chiến dịch gửi email bản tin (Newsletter Campaign).
 */
public final class NewsletterCampaign {

    /** Khóa chính định danh campaign. */
    private final UUID id;
    /** ID bài viết gắn với bản tin (null nếu Admin gửi bản tin thủ công không gắn bài). */
    private final UUID postId;
    /** Tiêu đề email bản tin. */
    private final String subject;
    /** Trạng thái chiến dịch: DRAFT | SENDING | SENT | FAILED. */
    private final CampaignStatus status;
    /** Số lượng email đã đưa vào hàng đợi gửi thành công. */
    private final int sentCount;
    /** Số lượng email lỗi (nếu có). */
    private final int failedCount;
    /** Thời điểm tạo campaign. */
    private final Instant createdAt;
    /** Thời điểm hoàn tất gửi campaign. */
    private final Instant sentAt;

    private NewsletterCampaign(
            UUID id,
            UUID postId,
            String subject,
            CampaignStatus status,
            int sentCount,
            int failedCount,
            Instant createdAt,
            Instant sentAt
    ) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.postId = postId;
        this.subject = Objects.requireNonNull(subject, "subject must not be null");
        this.status = Objects.requireNonNull(status, "status must not be null");
        this.sentCount = sentCount;
        this.failedCount = failedCount;
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt must not be null");
        this.sentAt = sentAt;
    }

    /**
     * Tạo mới một campaign ở trạng thái SENDING để bắt đầu chia lô gửi email.
     */
    public static NewsletterCampaign createSending(UUID postId, String subject, Instant now) {
        String trimmed = subject == null ? "" : subject.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("Campaign subject must not be blank");
        }
        return new NewsletterCampaign(UUID.randomUUID(), postId, trimmed, CampaignStatus.SENDING, 0, 0, now, null);
    }

    /**
     * Tái tạo domain object NewsletterCampaign từ dữ liệu đọc lên từ database.
     */
    public static NewsletterCampaign reconstitute(
            UUID id,
            UUID postId,
            String subject,
            CampaignStatus status,
            int sentCount,
            int failedCount,
            Instant createdAt,
            Instant sentAt
    ) {
        return new NewsletterCampaign(id, postId, subject, status, sentCount, failedCount, createdAt, sentAt);
    }

    /**
     * Đánh dấu campaign đã hoàn tất gửi với tổng số email thành công/lỗi.
     */
    public NewsletterCampaign markSent(int sent, int failed, Instant now) {
        return new NewsletterCampaign(id, postId, subject, CampaignStatus.SENT, sent, failed, createdAt, now);
    }

    /**
     * Đánh dấu campaign gặp lỗi (cho phép Admin retry qua UC-68).
     */
    public NewsletterCampaign markFailed(int sent, int failed) {
        return new NewsletterCampaign(id, postId, subject, CampaignStatus.FAILED, sent, failed, createdAt, sentAt);
    }

    /**
     * UC-68: Chuyển campaign từ trạng thái FAILED về SENDING để gửi lại.
     */
    public NewsletterCampaign prepareForRetry() {
        if (status != CampaignStatus.FAILED) {
            throw new IllegalArgumentException("Only FAILED campaigns can be retried");
        }
        return new NewsletterCampaign(id, postId, subject, CampaignStatus.SENDING, 0, 0, createdAt, null);
    }

    public UUID getId() {
        return id;
    }

    public UUID getPostId() {
        return postId;
    }

    public String getSubject() {
        return subject;
    }

    public CampaignStatus getStatus() {
        return status;
    }

    public int getSentCount() {
        return sentCount;
    }

    public int getFailedCount() {
        return failedCount;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getSentAt() {
        return sentAt;
    }
}
