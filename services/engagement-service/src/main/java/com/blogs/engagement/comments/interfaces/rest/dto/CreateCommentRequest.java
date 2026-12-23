package com.blogs.engagement.comments.interfaces.rest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

/**
 * Request body cho API UC-22: tạo bình luận gốc hoặc reply cấp 2.
 */
public record CreateCommentRequest(
        /** ID bài viết muốn bình luận. */
        @NotNull UUID postId,
        /** ID bình luận cha nếu đây là reply cấp 2 (có thể null). */
        UUID parentId,
        /** Nội dung bình luận (tối đa 2000 ký tự). */
        @NotBlank @Size(max = 2000) String content
) {
}
