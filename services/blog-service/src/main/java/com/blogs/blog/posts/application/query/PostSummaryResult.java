package com.blogs.blog.posts.application.query;

import com.blogs.blog.posts.domain.model.Post;
import com.blogs.blog.posts.domain.model.PostStatus;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

/**
 * Output DTO gọn nhẹ cho danh sách bài viết (UC-30), không kèm toàn bộ nội dung markdown/html.
 */
public record PostSummaryResult(
        UUID id,
        UUID authorId,
        String title,
        String slug,
        String excerpt,
        String coverImageUrl,
        PostStatus status,
        boolean featured,
        int readingTimeMin,
        Set<UUID> tagIds,
        Instant publishedAt,
        Instant scheduledAt,
        Instant trashedAt,
        Instant updatedAt
) {

    public static PostSummaryResult from(Post post) {
        return new PostSummaryResult(
                post.getId(),
                post.getAuthorId(),
                post.getTitle(),
                post.getSlug(),
                post.getExcerpt(),
                post.getCoverImageUrl(),
                post.getStatus(),
                post.isFeatured(),
                post.getReadingTimeMin(),
                post.getTagIds(),
                post.getPublishedAt(),
                post.getScheduledAt(),
                post.getTrashedAt(),
                post.getUpdatedAt()
        );
    }
}
