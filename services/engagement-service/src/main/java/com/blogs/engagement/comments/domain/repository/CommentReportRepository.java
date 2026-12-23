package com.blogs.engagement.comments.domain.repository;

import com.blogs.engagement.comments.domain.model.CommentReport;
import com.blogs.engagement.comments.domain.model.ReportStatus;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Port repository ở tầng domain cho entity CommentReport.
 */
public interface CommentReportRepository {

    /**
     * Lưu mới hoặc cập nhật một báo cáo vi phạm bình luận vào database.
     */
    CommentReport save(CommentReport report);

    /**
     * Tìm báo cáo vi phạm theo ID (UC-62).
     */
    Optional<CommentReport> findById(UUID id);

    /**
     * Admin: lấy danh sách báo cáo vi phạm (lọc theo status nếu khác null), mới nhất trước (UC-61).
     */
    List<CommentReport> findAllForAdmin(ReportStatus status);

    /**
     * Lấy danh sách commentId mà người dùng này đã từng báo cáo.
     */
    List<UUID> findReportedCommentIdsByReporterId(UUID reporterId);
}
