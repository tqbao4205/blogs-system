package com.blogs.engagement.comments.interfaces.rest.dto;

import com.blogs.engagement.comments.application.query.CommentResult;
import com.blogs.engagement.comments.domain.model.CommentStatus;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * DTO phản hồi REST API cho một bình luận (có thể lồng danh sách reply cấp 2).
 */
public record CommentResponse(
        UUID id,
        UUID postId,
        UUID authorId,
        String authorName,
        String authorAvatar,
        UUID parentId,
        String content,
        CommentStatus status,
        Instant createdAt,
        Instant updatedAt,
        List<CommentResponse> replies
) {
    /**
     * Ánh xạ đệ quy từ CommentResult sang CommentResponse (không kèm thông tin author).
     */
    public static CommentResponse from(CommentResult result) {
        return from(result, null, null);
    }

    /**
     * Ánh xạ đệ quy từ CommentResult sang CommentResponse kèm tên và avatar người bình luận.
     */
    public static CommentResponse from(CommentResult result, String authorName, String authorAvatar) {
        List<CommentResponse> replyResponses = result.replies().stream()
                .map(CommentResponse::from)
                .toList();
        return new CommentResponse(
                result.id(),
                result.postId(),
                result.authorId(),
                authorName,
                authorAvatar,
                result.parentId(),
                result.content(),
                result.status(),
                result.createdAt(),
                result.updatedAt(),
                replyResponses
        );
    }
}
