package com.blogs.blog.posts.interfaces.rest.dto;

import com.blogs.blog.posts.domain.model.Post;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.Set;
import java.util.UUID;

/**
 * Request body khi Admin cập nhật nội dung bài viết (UC-32).
 */
public record UpdatePostRequest(
        @NotBlank(message = "Post title is required")
        @Size(max = Post.MAX_TITLE_LENGTH, message = "Post title must be at most 255 characters")
        String title,

        @Size(max = Post.MAX_SLUG_LENGTH, message = "Post slug must be at most 280 characters")
        String slug,

        @Size(max = Post.MAX_EXCERPT_LENGTH, message = "Excerpt must be at most 500 characters")
        String excerpt,

        String contentMarkdown,
        String contentHtml,
        String coverImageUrl,
        boolean featured,

        @Size(max = Post.MAX_TITLE_LENGTH, message = "Meta title must be at most 255 characters")
        String metaTitle,

        @Size(max = Post.MAX_EXCERPT_LENGTH, message = "Meta description must be at most 500 characters")
        String metaDescription,

        String ogImageUrl,
        Set<UUID> tagIds
) {
}
