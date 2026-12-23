package com.blogs.blog.application.dto.tag;

import java.time.Instant;
import java.util.UUID;

/**
 * Output DTO trả về từ Application Layer cho cả API Admin và Public Tags.
 */
public record TagResult(
        UUID id,
        String name,
        String slug,
        String description,
        long postCount,
        Instant createdAt,
        Instant updatedAt
) {
}
