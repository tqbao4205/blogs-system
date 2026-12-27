package com.blogs.notification.consumer;

import com.blogs.notification.service.EmailService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.time.Duration;

/**
 * Kafka Consumer lắng nghe topic engagement.newsletter-events để gửi email xác nhận & email bản tin.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class NewsletterEventConsumer {

    private static final String IDEMPOTENCY_PREFIX = "blogs:notif:processed:";
    private static final Duration IDEMPOTENCY_TTL = Duration.ofHours(24);

    private final ObjectMapper objectMapper;
    private final StringRedisTemplate redisTemplate;
    private final EmailService emailService;

    @KafkaListener(topics = "${app.kafka.topics.newsletter-events:engagement.newsletter-events}")
    public void onNewsletterEvent(String payload) {
        String idempotencyKey = null;
        boolean acquired = false;
        try {
            JsonNode node = objectMapper.readTree(payload);
            String eventId = node.path("eventId").asText("");
            String eventType = node.path("eventType").asText("");

            if (!eventId.isBlank()) {
                idempotencyKey = IDEMPOTENCY_PREFIX + eventId;
                Boolean firstTime = redisTemplate.opsForValue()
                        .setIfAbsent(idempotencyKey, "1", IDEMPOTENCY_TTL);
                if (!Boolean.TRUE.equals(firstTime)) {
                    log.info("Skipping duplicate newsletter eventId={}", eventId);
                    return;
                }
                acquired = true;
            }

            switch (eventType) {
                case "NEWSLETTER_CONFIRM_REQUESTED" -> emailService.sendNewsletterConfirmEmail(
                        node.path("email").asText(),
                        node.path("confirmToken").asText()
                );
                case "NEWSLETTER_DELIVERY_REQUESTED" -> emailService.sendNewsletterDeliveryEmail(
                        node.path("email").asText(),
                        node.path("subject").asText(),
                        node.path("postSlug").asText(""),
                        node.path("excerpt").asText(""),
                        node.path("unsubToken").asText()
                );
                default -> log.debug("Ignoring unhandled newsletter eventType={}", eventType);
            }
        } catch (Exception e) {
            if (acquired && idempotencyKey != null) {
                redisTemplate.delete(idempotencyKey);
            }
            log.error("Failed to process newsletter event payload={}", payload, e);
            throw new IllegalStateException("Failed to process newsletter event", e);
        }
    }
}
