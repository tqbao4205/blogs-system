package com.blogs.blog.tags.application.command;

/**
 * Command đầu vào cho use case tạo Tag mới (UC-49).
 */
public record CreateTagCommand(
        String name,
        String slug,
        String description
) {
}
