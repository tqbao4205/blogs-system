package com.blogs.engagement.comments.application.query;

import com.blogs.engagement.comments.domain.model.CommentReport;
import com.blogs.engagement.comments.domain.model.ReportStatus;

import java.time.Instant;
import java.util.UUID;

/**
 * DTO kết quả trả về từ tầng Application cho một báo cáo vi phạm bình luận.
 */
public record CommentReportResult(
        UUID id,
        UUID commentId,
        UUID reporterId,
        String reason,
        ReportStatus status,
        Instant createdAt
) {
    /**
     * Chuyển đổi từ domain model CommentReport sang CommentReportResult.
     */
    public static CommentReportResult from(CommentReport report) {
        return new CommentReportResult(
                report.getId(),
                report.getCommentId(),
                report.getReporterId(),
                report.getReason(),
                report.getStatus(),
                report.getCreatedAt()
        );
    }
}
