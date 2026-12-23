package com.blogs.engagement.comments.infrastructure.persistence.adapter;

import com.blogs.engagement.comments.domain.model.Comment;
import com.blogs.engagement.comments.domain.model.CommentStatus;
import com.blogs.engagement.comments.domain.repository.CommentRepository;
import com.blogs.engagement.comments.infrastructure.persistence.entity.CommentJpaEntity;
import com.blogs.engagement.comments.infrastructure.persistence.repository.SpringDataCommentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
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
     * Admin: lấy danh sách bình luận theo trạng thái (hoặc tất cả nếu status == null), mới nhất trước.
     */
    @Override
    public List<Comment> findAllForAdmin(CommentStatus status) {
        List<CommentJpaEntity> entities = status == null
                ? springDataRepository.findAllByOrderByCreatedAtDesc()
                : springDataRepository.findByStatusOrderByCreatedAtDesc(status);
        return entities.stream().map(this::toDomain).toList();
    }

    /**
     * Tìm một bình luận theo ID trong database và chuyển sang domain model.
     */
    @Override
    public Optional<Comment> findById(UUID id) {
        return springDataRepository.findById(id).map(this::toDomain);
    }

    /**
     * Lưu mới hoặc cập nhật bình luận vào database và trả về domain model đã lưu.
     */
    @Override
    public Comment save(Comment comment) {
        CommentJpaEntity entity = new CommentJpaEntity(
                comment.getId(),
                comment.getPostId(),
                comment.getAuthorId(),
                comment.getParentId(),
                comment.getContent(),
                comment.getStatus(),
                comment.getCreatedAt(),
                comment.getUpdatedAt()
        );
        return toDomain(springDataRepository.save(entity));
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
