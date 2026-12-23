package com.blogs.engagement.comments.infrastructure.persistence.repository;

import com.blogs.engagement.comments.infrastructure.persistence.entity.CommentReportJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

/**
 * Spring Data JPA repository cho bảng comment_reports.
 */
public interface SpringDataCommentReportRepository extends JpaRepository<CommentReportJpaEntity, UUID> {
}
