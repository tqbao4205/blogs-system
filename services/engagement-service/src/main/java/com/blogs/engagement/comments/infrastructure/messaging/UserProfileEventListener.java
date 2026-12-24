package com.blogs.engagement.comments.infrastructure.messaging;

import com.blogs.engagement.comments.infrastructure.persistence.repository.SpringDataAuthorProfileRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

/**
 * Kafka Consumer lắng nghe topic identity.user-events từ identity-service
 * để đồng bộ thông tin hiển thị (displayName, avatarUrl) vào bảng replica author_profiles.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class UserProfileEventListener {

    private final SpringDataAuthorProfileRepository authorProfileRepository;
    private final ObjectMapper objectMapper;

    /**
     * Xử lý message JSON từ Kafka topic identity.user-events.
     * Chỉ đồng bộ các event PROFILE_UPDATED có đầy đủ userId và displayName.
     * Dùng upsertIfNewer để đảm bảo idempotent và chống event cũ ghi đè event mới.
     */
    @Transactional
    @KafkaListener(
            topics = "${app.kafka.user-events-topic:identity.user-events}",
            groupId = "${spring.kafka.consumer.group-id:engagement-service}"
    )
    public void onUserEvent(String rawPayload) {
        try {
            JsonNode root = objectMapper.readTree(rawPayload);
            String eventType = root.path("eventType").asText("");
            JsonNode data = root.has("payload") ? root.get("payload") : root;

            if (!eventType.isEmpty() && !"PROFILE_UPDATED".equals(eventType)) {
                return;
            }
            if (!data.hasNonNull("userId") || !data.hasNonNull("displayName")) {
                return;
            }

            UUID userId = UUID.fromString(data.get("userId").asText());
            String displayName = data.get("displayName").asText();
            String avatarUrl = data.hasNonNull("avatarUrl") ? data.get("avatarUrl").asText() : null;
            Instant occurredAt = data.hasNonNull("occurredAt")
                    ? Instant.parse(data.get("occurredAt").asText())
                    : Instant.now();

            int updated = authorProfileRepository.upsertIfNewer(userId, displayName, avatarUrl, occurredAt);
            log.info("Synced author_profile userId={} updatedRows={}", userId, updated);
        } catch (Exception e) {
            log.error("Failed to process user event payload={}", rawPayload, e);
        }
    }
}
