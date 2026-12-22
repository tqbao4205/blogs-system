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

@Slf4j
@Component
@RequiredArgsConstructor
public class IdentityEventConsumer {

    private static final String IDEMPOTENCY_PREFIX = "blogs:notif:processed:";
    private static final Duration IDEMPOTENCY_TTL = Duration.ofHours(24);

    private final ObjectMapper objectMapper;
    private final StringRedisTemplate redisTemplate;
    private final EmailService emailService;

    @KafkaListener(topics = "${app.kafka.topics.user-events:identity.user-events}")
    public void onIdentityEvent(String payload) {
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
                    log.info("Skipping duplicate eventId={}", eventId);
                    return;
                }
                acquired = true;
            }

            switch (eventType) {
                case "USER_REGISTERED" -> log.info("Skipping welcome email for eventId={}", eventId);
                case "VERIFICATION_EMAIL_REQUESTED" -> emailService.sendVerificationEmail(
                        node.path("email").asText(),
                        node.path("displayName").asText(),
                        node.path("verificationToken").asText()
                );
                case "PASSWORD_RESET_REQUESTED" -> emailService.sendPasswordResetEmail(
                        node.path("email").asText(),
                        node.path("displayName").asText(),
                        node.path("resetToken").asText(),
                        node.path("admin").asBoolean(false)
                );
                case "MEMBER_SUSPENDED" -> emailService.sendAccountSuspendedEmail(
                        node.path("email").asText(),
                        node.path("displayName").asText()
                );
                default -> log.debug("Ignoring unhandled eventType={}", eventType);
            }
        } catch (Exception e) {
            if (acquired && idempotencyKey != null) {
                redisTemplate.delete(idempotencyKey);
            }
            log.error("Failed to process identity event payload={}", payload, e);
            throw new IllegalStateException("Failed to process identity event", e);
        }
    }
}
