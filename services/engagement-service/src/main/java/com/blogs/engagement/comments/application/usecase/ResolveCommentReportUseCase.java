package com.blogs.engagement.comments.application.usecase;

import com.blogs.engagement.comments.application.query.CommentReportResult;
import com.blogs.engagement.comments.domain.model.CommentReport;
import com.blogs.engagement.comments.domain.model.ReportStatus;
import com.blogs.engagement.comments.domain.repository.CommentReportRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * UC-62: Admin xử lý báo cáo vi phạm bình luận (đánh dấu RESOLVED hoặc DISMISSED).
 */
@Service
@RequiredArgsConstructor
public class ResolveCommentReportUseCase {

    private final CommentReportRepository commentReportRepository;

    @Transactional
    public CommentReportResult execute(UUID reportId, ReportStatus targetStatus) {
        if (targetStatus != ReportStatus.RESOLVED && targetStatus != ReportStatus.DISMISSED) {
            throw new IllegalArgumentException("Target status must be RESOLVED or DISMISSED");
        }
        CommentReport report = commentReportRepository.findById(reportId)
                .orElseThrow(() -> new IllegalArgumentException("Report not found"));
        CommentReport saved = commentReportRepository.save(report.withStatus(targetStatus));
        return CommentReportResult.from(saved);
    }
}
