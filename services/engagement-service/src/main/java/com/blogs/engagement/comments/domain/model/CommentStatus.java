package com.blogs.engagement.comments.domain.model;

/**
 * Trạng thái hiển thị của một bình luận trong hệ thống.
 */
public enum CommentStatus {
    /** Bình luận đang hiển thị công khai cho độc giả. */
    VISIBLE,
    /** Bình luận bị Admin ẩn do vi phạm hoặc cần kiểm duyệt. */
    HIDDEN,
    /** Bình luận đã bị xóa mềm (giữ lại record để không làm gãy nhánh reply cấp 2). */
    DELETED
}
