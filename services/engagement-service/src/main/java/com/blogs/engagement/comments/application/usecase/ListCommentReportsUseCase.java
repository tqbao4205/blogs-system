package com.blogs.engagement.comments.application.usecase;

import com.blogs.engagement.comments.application.query.CommentReportResult;
import com.blogs.engagement.comments.domain.model.ReportStatus;
import com.blogs.engagement.comments.domain.repository.CommentReportRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * UC-61: Admin xem danh sách báo cáo vi phạm bình luận (có thể lọc theo status OPEN / RESOLVED / DISMISSED).
 */
@Service
@RequiredArgsConstructor
public class ListCommentReportsUseCase {

    private final CommentReportRepository commentReportRepository;

    @Transactional(readOnly = true)
    public List<CommentReportResult> execute(ReportStatus status) {
        return commentReportRepository.findAllForAdmin(status).stream()
                .map(CommentReportResult::from)
                .toList();
    }
}
