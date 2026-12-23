package com.blogs.engagement.comments.domain.repository;

import com.blogs.engagement.comments.domain.model.CommentReport;

import java.util.List;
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
     * Lấy danh sách commentId mà người dùng này đã từng báo cáo.
     */
    List<UUID> findReportedCommentIdsByReporterId(UUID reporterId);
}
