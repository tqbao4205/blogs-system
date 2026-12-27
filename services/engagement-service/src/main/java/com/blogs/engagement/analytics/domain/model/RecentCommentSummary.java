package com.blogs.engagement.analytics.domain.model;

import java.time.Instant;
import java.util.UUID;

/**
 * Tóm tắt bình luận mới nhất hiển thị trên Analytics Dashboard (UC-69).
 */
public record RecentCommentSummary(
        UUID id,
        UUID postId,
        UUID authorId,
        String authorName,
        String content,
        String status,
        Instant createdAt
) {
}
