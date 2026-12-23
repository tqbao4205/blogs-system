package com.blogs.engagement.comments.infrastructure.persistence.adapter;

import com.blogs.engagement.comments.domain.model.CommentReport;
import com.blogs.engagement.comments.domain.model.ReportStatus;
import com.blogs.engagement.comments.domain.repository.CommentReportRepository;
import com.blogs.engagement.comments.infrastructure.persistence.entity.CommentReportJpaEntity;
import com.blogs.engagement.comments.infrastructure.persistence.repository.SpringDataCommentReportRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Adapter cài đặt CommentReportRepository ở tầng Infrastructure bằng Spring Data JPA.
 */
@Component
@RequiredArgsConstructor
public class CommentReportRepositoryAdapter implements CommentReportRepository {

    private final SpringDataCommentReportRepository springDataRepository;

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
        return toDomain(springDataRepository.save(entity));
    }

    @Override
    public Optional<CommentReport> findById(UUID id) {
        return springDataRepository.findById(id).map(this::toDomain);
    }

    @Override
    public List<CommentReport> findAllForAdmin(ReportStatus status) {
        List<CommentReportJpaEntity> entities = status == null
                ? springDataRepository.findAllByOrderByCreatedAtDesc()
                : springDataRepository.findByStatusOrderByCreatedAtDesc(status);
        return entities.stream().map(this::toDomain).toList();
    }

    @Override
    public List<UUID> findReportedCommentIdsByReporterId(UUID reporterId) {
        return springDataRepository.findReportedCommentIdsByReporterId(reporterId);
    }

    private CommentReport toDomain(CommentReportJpaEntity e) {
        return CommentReport.reconstitute(
                e.getId(),
                e.getCommentId(),
                e.getReporterId(),
                e.getReason(),
                e.getStatus(),
                e.getCreatedAt()
        );
    }
}
