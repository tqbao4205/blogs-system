package com.blogs.engagement.comments.domain.repository;

import com.blogs.engagement.comments.domain.model.CommentReport;

/**
 * Port repository ở tầng domain cho entity CommentReport.
 */
public interface CommentReportRepository {

    /**
     * Lưu mới hoặc cập nhật một báo cáo vi phạm bình luận vào database.
     */
    CommentReport save(CommentReport report);
}
