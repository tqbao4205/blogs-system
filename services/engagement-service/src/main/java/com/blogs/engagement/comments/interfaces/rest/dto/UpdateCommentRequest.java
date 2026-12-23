package com.blogs.engagement.comments.interfaces.rest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request body cho API UC-23: chỉnh sửa nội dung bình luận chính chủ.
 */
public record UpdateCommentRequest(
        /** Nội dung bình luận mới (tối đa 2000 ký tự). */
        @NotBlank @Size(max = 2000) String content
) {
}
