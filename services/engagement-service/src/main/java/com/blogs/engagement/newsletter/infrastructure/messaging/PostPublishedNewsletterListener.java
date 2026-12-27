package com.blogs.engagement.newsletter.infrastructure.messaging;

import com.blogs.engagement.newsletter.application.usecase.SendNewsletterCampaignUseCase;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Kafka Consumer lắng nghe topic blog.post-events từ blog-service.
 * Khi có bài viết mới được xuất bản (POST_PUBLISHED), tự động kích hoạt UC-72 gửi Newsletter.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PostPublishedNewsletterListener {

    private final SendNewsletterCampaignUseCase sendNewsletterCampaignUseCase;
    private final ObjectMapper objectMapper;

    @KafkaListener(
            topics = "${app.kafka.blog-events-topic:blog.post-events}",
            groupId = "${spring.kafka.consumer.group-id:engagement-service}"
    )
    public void onPostEvent(String rawPayload) {
        try {
            JsonNode root = objectMapper.readTree(rawPayload);
            String eventType = root.path("eventType").asText("");
            JsonNode data = root.has("payload") ? root.get("payload") : root;

            if (!eventType.isEmpty() && !"POST_PUBLISHED".equals(eventType)) {
                return;
            }
            if (!data.hasNonNull("postId") || !data.hasNonNull("title")) {
                return;
            }

            UUID postId = UUID.fromString(data.get("postId").asText());
            String title = data.get("title").asText();
            String slug = data.hasNonNull("slug") ? data.get("slug").asText() : null;
            String excerpt = data.hasNonNull("excerpt") ? data.get("excerpt").asText() : "";

            sendNewsletterCampaignUseCase.execute(postId, title, slug, excerpt);
            log.info("Triggered newsletter campaign for published postId={} title={}", postId, title);
        } catch (Exception e) {
            log.error("Failed to trigger newsletter for post event payload={}", rawPayload, e);
        }
    }
}
