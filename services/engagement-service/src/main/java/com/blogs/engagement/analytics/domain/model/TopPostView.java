package com.blogs.engagement.analytics.domain.model;

import java.util.UUID;

/**
 * Thống kê tổng lượt xem theo bài viết (Top Posts UC-69).
 */
public record TopPostView(
        UUID postId,
        long views
) {
}
