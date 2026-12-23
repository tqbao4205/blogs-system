package com.blogs.engagement.comments.application.query;

import com.blogs.engagement.comments.domain.model.Comment;
import com.blogs.engagement.comments.domain.model.CommentStatus;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * DTO kết quả trả về từ tầng Application cho một bình luận (kèm danh sách reply cấp 2).
 */
public record CommentResult(
        UUID id,
        UUID postId,
        UUID authorId,
        UUID parentId,
        String content,
        CommentStatus status,
        Instant createdAt,
        Instant updatedAt,
        List<CommentResult> replies
) {
    /**
     * Chuyển đổi từ domain model Comment sang CommentResult kèm danh sách reply cấp 2.
     */
    public static CommentResult from(Comment comment, List<CommentResult> replies) {
        return new CommentResult(
                comment.getId(),
                comment.getPostId(),
                comment.getAuthorId(),
                comment.getParentId(),
                comment.getContent(),
                comment.getStatus(),
                comment.getCreatedAt(),
                comment.getUpdatedAt(),
                replies
        );
    }
}
