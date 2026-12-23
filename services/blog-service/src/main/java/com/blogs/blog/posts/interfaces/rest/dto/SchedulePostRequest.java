package com.blogs.blog.posts.interfaces.rest.dto;

import jakarta.validation.constraints.NotNull;

import java.time.Instant;

/**
 * Request body khi Admin hẹn giờ tự động xuất bản bài viết (UC-35).
 */
public record SchedulePostRequest(
        @NotNull(message = "Scheduled time is required")
        Instant scheduledAt
) {
}
