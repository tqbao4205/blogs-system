package com.blogs.blog.posts.application.command;

import java.util.Set;
import java.util.UUID;

/**
 * Command đầu vào cho use case tạo bản nháp bài viết mới (UC-31).
 */
public record CreatePostCommand(
        UUID authorId,
        String title,
        String slug,
        String excerpt,
        String contentMarkdown,
        String contentHtml,
        String coverImageUrl,
        boolean featured,
        String metaTitle,
        String metaDescription,
        String ogImageUrl,
        Set<UUID> tagIds
) {
}
