package com.blogs.engagement.comments.infrastructure.websocket;

import com.blogs.engagement.comments.application.port.CommentEventPublisher;
import com.blogs.engagement.comments.application.port.CommentEventType;
import com.blogs.engagement.comments.application.query.CommentResult;
import com.blogs.engagement.comments.interfaces.rest.dto.CommentResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

/**
 * Adapter phát sự kiện bình luận realtime qua STOMP WebSocket tới topic của bài viết.
 */
@Component
@RequiredArgsConstructor
public class StompCommentEventPublisher implements CommentEventPublisher {

    /** Template của Spring để gửi message tới các client đã subscribe topic. */
    private final SimpMessagingTemplate messagingTemplate;

    /** Payload gửi xuống client gồm loại sự kiện và dữ liệu bình luận. */
    public record CommentRealtimeEvent(CommentEventType type, CommentResponse comment) {
    }

    /**
     * Gửi sự kiện tới /topic/posts/{postId}/comments để mọi độc giả đang mở bài viết cập nhật tức thì.
     */
    @Override
    public void publish(CommentEventType type, CommentResult comment) {
        String destination = "/topic/posts/" + comment.postId() + "/comments";
        CommentRealtimeEvent payload = new CommentRealtimeEvent(type, CommentResponse.from(comment));
        messagingTemplate.convertAndSend(destination, payload);
    }
}
