package com.blogs.engagement.comments.infrastructure.persistence.adapter;

import com.blogs.engagement.comments.domain.model.Comment;
import com.blogs.engagement.comments.domain.model.CommentStatus;
import com.blogs.engagement.comments.domain.repository.CommentRepository;
import com.blogs.engagement.comments.infrastructure.persistence.entity.CommentJpaEntity;
import com.blogs.engagement.comments.infrastructure.persistence.repository.SpringDataCommentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

/**
 * Adapter cài đặt CommentRepository ở tầng Infrastructure bằng Spring Data JPA.
 */
@Component
@RequiredArgsConstructor
public class CommentRepositoryAdapter implements CommentRepository {

    private final SpringDataCommentRepository springDataRepository;

    /**
     * Truy vấn các bình luận VISIBLE của bài viết và ánh xạ sang domain model Comment.
     */
    @Override
    public List<Comment> findVisibleByPostId(UUID postId) {
        return springDataRepository
                .findByPostIdAndStatusOrderByCreatedAtAsc(postId, CommentStatus.VISIBLE)
                .stream()
                .map(this::toDomain)
                .toList();
    }

    /**
     * Chuyển đổi JPA Entity sang domain model Comment.
     */
    private Comment toDomain(CommentJpaEntity e) {
        return Comment.reconstitute(
                e.getId(),
                e.getPostId(),
                e.getAuthorId(),
                e.getParentId(),
                e.getContent(),
                e.getStatus(),
                e.getCreatedAt(),
                e.getUpdatedAt()
        );
    }
}
