package com.blogs.blog.posts.domain.model;

import java.time.Instant;
import java.util.UUID;

/**
 * Snapshot bất biến lưu lịch sử một phiên bản chỉnh sửa của bài viết (UC-38 -> UC-41).
 */
public record PostRevision(
        UUID id,                // Khóa chính định danh phiên bản
        UUID postId,            // ID bài viết gốc (tham chiếu posts.id)
        UUID editorId,          // ID người thực hiện chỉnh sửa phiên bản này
        int revisionNumber,     // Số thứ tự phiên bản (1, 2, 3...) trong phạm vi 1 bài viết
        String title,           // Snapshot tiêu đề tại thời điểm lưu
        String excerpt,         // Snapshot tóm tắt tại thời điểm lưu
        String contentMarkdown, // Snapshot nội dung Markdown tại thời điểm lưu
        Instant createdAt       // Thời điểm tạo phiên bản này
) {

    public static PostRevision snapshot(Post post, UUID editorId, int revisionNumber, Instant now) {
        return new PostRevision(
                UUID.randomUUID(),
                post.getId(),
                editorId,
                revisionNumber,
                post.getTitle(),
                post.getExcerpt(),
                post.getContentMarkdown(),
                now
        );
    }
}
