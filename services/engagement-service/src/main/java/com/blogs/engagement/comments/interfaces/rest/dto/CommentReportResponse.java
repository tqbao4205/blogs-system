package com.blogs.engagement.comments.interfaces.rest.dto;

import com.blogs.engagement.comments.application.query.CommentReportResult;
import com.blogs.engagement.comments.domain.model.ReportStatus;

import java.time.Instant;
import java.util.UUID;

/**
 * DTO phản hồi REST API cho một báo cáo vi phạm bình luận.
 */
public record CommentReportResponse(
        UUID id,
        UUID commentId,
        UUID reporterId,
        String reason,
        ReportStatus status,
        Instant createdAt
) {
    /**
     * Chuyển đổi từ CommentReportResult sang CommentReportResponse.
     */
    public static CommentReportResponse from(CommentReportResult result) {
        return new CommentReportResponse(
                result.id(),
                result.commentId(),
                result.reporterId(),
                result.reason(),
                result.status(),
                result.createdAt()
        );
    }
}
