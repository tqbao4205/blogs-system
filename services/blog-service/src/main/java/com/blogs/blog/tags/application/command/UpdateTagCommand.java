package com.blogs.blog.tags.application.command;

import java.util.UUID;

/**
 * Command đầu vào cho use case cập nhật Tag (UC-50).
 */
public record UpdateTagCommand(
        UUID id,
        String name,
        String slug,
        String description
) {
}
