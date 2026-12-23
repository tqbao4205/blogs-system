package com.blogs.engagement.comments.infrastructure.persistence.repository;

import com.blogs.engagement.comments.domain.model.CommentStatus;
import com.blogs.engagement.comments.infrastructure.persistence.entity.CommentJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

/**
 * Spring Data JPA repository cho bảng comments.
 */
public interface SpringDataCommentRepository extends JpaRepository<CommentJpaEntity, UUID> {

    /**
     * Lấy tất cả bình luận của một bài viết theo trạng thái, sắp xếp từ cũ đến mới.
     */
    List<CommentJpaEntity> findByPostIdAndStatusOrderByCreatedAtAsc(UUID postId, CommentStatus status);
}
