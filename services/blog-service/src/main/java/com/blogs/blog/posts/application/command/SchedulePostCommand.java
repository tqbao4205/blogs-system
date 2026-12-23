package com.blogs.blog.posts.application.command;

import java.time.Instant;
import java.util.UUID;

/**
 * Command đầu vào cho use case hẹn giờ xuất bản bài viết (UC-35).
 */
public record SchedulePostCommand(
        UUID postId,
        Instant scheduledAt
) {
}
