package com.blogs.blog.posts.application.query;

import com.blogs.blog.posts.domain.model.Post;
import com.blogs.blog.posts.domain.model.PostStatus;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

/**
 * Output DTO đầy đủ cho màn hình Editor & Preview (UC-33).
 */
public record PostDetailResult(
        UUID id,
        UUID authorId,
        String title,
        String slug,
        String excerpt,
        String contentMarkdown,
        String contentHtml,
        String coverImageUrl,
        PostStatus status,
        boolean featured,
        int readingTimeMin,
        Instant publishedAt,
        Instant scheduledAt,
        Instant trashedAt,
        String metaTitle,
        String metaDescription,
        String ogImageUrl,
        Set<UUID> tagIds,
        Instant createdAt,
        Instant updatedAt
) {

    public static PostDetailResult from(Post post) {
        return new PostDetailResult(
                post.getId(),
                post.getAuthorId(),
                post.getTitle(),
                post.getSlug(),
                post.getExcerpt(),
                post.getContentMarkdown(),
                post.getContentHtml(),
                post.getCoverImageUrl(),
                post.getStatus(),
                post.isFeatured(),
                post.getReadingTimeMin(),
                post.getPublishedAt(),
                post.getScheduledAt(),
                post.getTrashedAt(),
                post.getMetaTitle(),
                post.getMetaDescription(),
                post.getOgImageUrl(),
                post.getTagIds(),
                post.getCreatedAt(),
                post.getUpdatedAt()
        );
    }
}
