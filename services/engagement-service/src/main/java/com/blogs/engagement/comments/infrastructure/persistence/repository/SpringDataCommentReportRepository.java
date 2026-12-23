package com.blogs.engagement.comments.infrastructure.persistence.repository;

import com.blogs.engagement.comments.domain.model.ReportStatus;
import com.blogs.engagement.comments.infrastructure.persistence.entity.CommentReportJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

/**
 * Spring Data JPA repository cho bảng comment_reports.
 */
public interface SpringDataCommentReportRepository extends JpaRepository<CommentReportJpaEntity, UUID> {

    /** Lấy danh sách commentId mà một người dùng đã từng báo cáo. */
    @Query("SELECT DISTINCT r.commentId FROM CommentReportJpaEntity r WHERE r.reporterId = :reporterId")
    List<UUID> findReportedCommentIdsByReporterId(@Param("reporterId") UUID reporterId);

    /** Admin: lấy tất cả báo cáo vi phạm, mới nhất lên trước (UC-61). */
    List<CommentReportJpaEntity> findAllByOrderByCreatedAtDesc();

    /** Admin: lọc báo cáo vi phạm theo trạng thái, mới nhất lên trước (UC-61). */
    List<CommentReportJpaEntity> findByStatusOrderByCreatedAtDesc(ReportStatus status);
}
