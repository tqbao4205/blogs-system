package com.blogs.blog.posts.application.port;

import com.blogs.blog.posts.domain.event.PostPublishedEvent;

/**
 * Output Port (interface) dùng để phát domain event từ tầng Application.
 * Implementation thực tế ở tầng Infrastructure sẽ ghi event vào bảng outbox_events
 * (cùng transaction DB) để OutboxRelayJob gửi lên Kafka.
 */
public interface BlogEventPublisherPort {

    void publishPostPublished(PostPublishedEvent event);
}
