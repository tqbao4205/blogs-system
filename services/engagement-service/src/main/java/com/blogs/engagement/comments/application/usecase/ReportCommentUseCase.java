package com.blogs.engagement.comments.application.usecase;

import com.blogs.engagement.comments.application.query.CommentReportResult;
import com.blogs.engagement.comments.domain.model.CommentReport;
import com.blogs.engagement.comments.domain.repository.CommentReportRepository;
import com.blogs.engagement.comments.domain.repository.CommentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

/**
 * UC-25: Báo cáo bình luận vi phạm gửi lên Admin để kiểm duyệt.
 */
@Service
@RequiredArgsConstructor
public class ReportCommentUseCase {

    /** Repository kiểm tra sự tồn tại của bình luận. */
    private final CommentRepository commentRepository;
    /** Repository lưu trữ báo cáo vi phạm. */
    private final CommentReportRepository commentReportRepository;

    /**
     * Thực thi báo cáo bình luận vi phạm:
     * 1. Xác minh bình luận tồn tại trong hệ thống.
     * 2. Tạo báo cáo mới ở trạng thái OPEN và lưu vào bảng comment_reports.
     */
    @Transactional
    public CommentReportResult execute(UUID commentId, UUID reporterId, String reason) {
        var comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new IllegalArgumentException("Comment not found"));
        if (comment.getAuthorId().equals(reporterId)) {
            throw new IllegalArgumentException("You cannot report your own comment");
        }

        CommentReport report = CommentReport.create(commentId, reporterId, reason, Instant.now());
        CommentReport saved = commentReportRepository.save(report);
        return CommentReportResult.from(saved);
    }
}
