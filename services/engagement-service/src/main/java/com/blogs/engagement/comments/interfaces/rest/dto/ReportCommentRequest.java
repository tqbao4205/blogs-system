package com.blogs.engagement.comments.interfaces.rest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request body cho API UC-25: báo cáo bình luận vi phạm.
 */
public record ReportCommentRequest(
        /** Lý do báo cáo vi phạm (tối đa 500 ký tự). */
        @NotBlank @Size(max = 500) String reason
) {
}
