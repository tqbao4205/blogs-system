package com.blogs.engagement.comments.domain.model;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Domain model đại diện cho một báo cáo vi phạm bình luận do độc giả gửi.
 */
public final class CommentReport {

    /** Khóa chính định danh báo cáo. */
    private final UUID id;
    /** ID bình luận bị báo cáo. */
    private final UUID commentId;
    /** ID người dùng gửi báo cáo. */
    private final UUID reporterId;
    /** Lý do báo cáo vi phạm. */
    private final String reason;
    /** Trạng thái xử lý (OPEN / RESOLVED / DISMISSED). */
    private final ReportStatus status;
    /** Thời điểm gửi báo cáo. */
    private final Instant createdAt;

    private CommentReport(
            UUID id,
            UUID commentId,
            UUID reporterId,
            String reason,
            ReportStatus status,
            Instant createdAt
    ) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.commentId = Objects.requireNonNull(commentId, "commentId must not be null");
        this.reporterId = Objects.requireNonNull(reporterId, "reporterId must not be null");
        this.reason = Objects.requireNonNull(reason, "reason must not be null");
        this.status = Objects.requireNonNull(status, "status must not be null");
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt must not be null");
    }

    /**
     * Tạo mới một báo cáo vi phạm ở trạng thái OPEN.
     */
    public static CommentReport create(UUID commentId, UUID reporterId, String reason, Instant now) {
        String trimmed = reason == null ? "" : reason.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("Report reason must not be blank");
        }
        return new CommentReport(UUID.randomUUID(), commentId, reporterId, trimmed, ReportStatus.OPEN, now);
    }

    /**
     * Tái tạo domain object CommentReport từ dữ liệu đọc lên từ database.
     */
    public static CommentReport reconstitute(
            UUID id,
            UUID commentId,
            UUID reporterId,
            String reason,
            ReportStatus status,
            Instant createdAt
    ) {
        return new CommentReport(id, commentId, reporterId, reason, status, createdAt);
    }

    /**
     * Trả về bản sao CommentReport với trạng thái xử lý mới (RESOLVED / DISMISSED).
     */
    public CommentReport withStatus(ReportStatus newStatus) {
        return new CommentReport(id, commentId, reporterId, reason, Objects.requireNonNull(newStatus), createdAt);
    }

    public UUID getId() {
        return id;
    }

    public UUID getCommentId() {
        return commentId;
    }

    public UUID getReporterId() {
        return reporterId;
    }

    public String getReason() {
        return reason;
    }

    public ReportStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
