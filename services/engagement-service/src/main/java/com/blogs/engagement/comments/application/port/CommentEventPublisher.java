package com.blogs.engagement.comments.application.port;

import com.blogs.engagement.comments.application.query.CommentResult;

/**
 * Port ở tầng Application dùng để phát sự kiện bình luận realtime tới các client đang xem bài viết.
 */
public interface CommentEventPublisher {

    /**
     * Phát sự kiện thay đổi bình luận tới topic của bài viết tương ứng.
     */
    void publish(CommentEventType type, CommentResult comment);
}
