package com.blogs.engagement.comments.application.port;

/**
 * Loại sự kiện bình luận được broadcast realtime qua WebSocket STOMP.
 */
public enum CommentEventType {
    /** Có bình luận hoặc reply mới được tạo. */
    CREATED,
    /** Bình luận vừa được chỉnh sửa nội dung. */
    UPDATED,
    /** Bình luận bị xóa mềm (bởi chính chủ hoặc Admin). */
    DELETED,
    /** Bình luận bị Admin ẩn. */
    HIDDEN,
    /** Bình luận được Admin hiện lại. */
    UNHIDDEN
}
