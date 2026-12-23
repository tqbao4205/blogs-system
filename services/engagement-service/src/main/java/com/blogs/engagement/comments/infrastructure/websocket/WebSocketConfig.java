package com.blogs.engagement.comments.infrastructure.websocket;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

/**
 * Cấu hình STOMP over WebSocket cho tính năng bình luận realtime.
 */
@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    /** Origin của frontend được phép kết nối WebSocket (mặc định http://localhost:5173). */
    @Value("${app.frontend-url:http://localhost:5173}")
    private String frontendUrl;

    /**
     * Bật in-memory SimpleBroker cho các topic bắt đầu bằng /topic.
     * Client sẽ subscribe vào /topic/posts/{postId}/comments để nhận sự kiện realtime.
     */
    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        registry.enableSimpleBroker("/topic");
        registry.setApplicationDestinationPrefixes("/app");
    }

    /**
     * Đăng ký endpoint WebSocket /ws/comments cho client kết nối STOMP.
     */
    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/ws/comments")
                .setAllowedOriginPatterns(frontendUrl, "http://localhost:*");
    }
}
