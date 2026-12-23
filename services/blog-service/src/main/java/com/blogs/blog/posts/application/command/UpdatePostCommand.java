package com.blogs.blog.posts.application.command;

import java.util.Set;
import java.util.UUID;

/**
 * Command đầu vào cho use case cập nhật nội dung bài viết (UC-32).
 */
public record UpdatePostCommand(
        UUID postId,
        UUID editorId,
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
