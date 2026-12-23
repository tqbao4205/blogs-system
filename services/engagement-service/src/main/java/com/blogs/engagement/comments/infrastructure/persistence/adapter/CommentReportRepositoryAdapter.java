package com.blogs.engagement.comments.infrastructure.persistence.adapter;

import com.blogs.engagement.comments.domain.model.CommentReport;
import com.blogs.engagement.comments.domain.repository.CommentReportRepository;
import com.blogs.engagement.comments.infrastructure.persistence.entity.CommentReportJpaEntity;
import com.blogs.engagement.comments.infrastructure.persistence.repository.SpringDataCommentReportRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Adapter cài đặt CommentReportRepository ở tầng Infrastructure bằng Spring Data JPA.
 */
@Component
@RequiredArgsConstructor
public class CommentReportRepositoryAdapter implements CommentReportRepository {

    private final SpringDataCommentReportRepository springDataRepository;

    /**
     * Lưu báo cáo vi phạm bình luận vào DB và trả về domain model đã lưu.
     */
    @Override
    public CommentReport save(CommentReport report) {
        CommentReportJpaEntity entity = new CommentReportJpaEntity(
                report.getId(),
                report.getCommentId(),
                report.getReporterId(),
                report.getReason(),
                report.getStatus(),
                report.getCreatedAt()
        );
        CommentReportJpaEntity saved = springDataRepository.save(entity);
        return CommentReport.reconstitute(
                saved.getId(),
                saved.getCommentId(),
                saved.getReporterId(),
                saved.getReason(),
                saved.getStatus(),
                saved.getCreatedAt()
        );
    }
}
