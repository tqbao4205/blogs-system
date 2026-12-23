package com.blogs.blog.posts.domain.event;

import java.time.Instant;
import java.util.UUID;

/**
 * Domain Event phát sinh khi một bài viết được xuất bản (UC-34 hoặc UC-71).
 * Được ghi vào bảng outbox_events cùng transaction với Post, rồi đẩy lên Kafka topic blog.post-events.
 */
public record PostPublishedEvent(
        UUID eventId,       // ID duy nhất của event (phục vụ idempotency phía consumer)
        UUID postId,        // ID bài viết vừa xuất bản
        UUID authorId,      // ID tác giả bài viết
        String title,       // Tiêu đề bài viết
        String slug,        // Đường dẫn URL slug của bài viết
        String excerpt,     // Tóm tắt ngắn (dùng cho email Newsletter / notification)
        Instant publishedAt // Thời điểm xuất bản
) {
}
