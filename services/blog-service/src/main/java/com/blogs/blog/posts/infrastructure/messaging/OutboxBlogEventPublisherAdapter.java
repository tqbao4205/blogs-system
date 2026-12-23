package com.blogs.blog.posts.infrastructure.messaging;

import com.blogs.blog.posts.application.port.BlogEventPublisherPort;
import com.blogs.blog.posts.domain.event.PostPublishedEvent;
import com.blogs.common.outbox.OutboxService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Adapter hiện thực BlogEventPublisherPort bằng Transactional Outbox (common-outbox).
 * Ghi event vào bảng outbox_events cùng transaction với Post để đảm bảo không mất event.
 */
@Component
@RequiredArgsConstructor
public class OutboxBlogEventPublisherAdapter implements BlogEventPublisherPort {

    private final OutboxService outboxService;

    @Override
    public void publishPostPublished(PostPublishedEvent event) {
        outboxService.saveEvent(
                event.eventId(),
                "POST",
                event.postId(),
                "POST_PUBLISHED",
                event,
                event.publishedAt()
        );
    }
}
