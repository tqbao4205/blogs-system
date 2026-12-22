package com.blogs.identity.infrastructure.messaging;

import com.blogs.identity.infrastructure.messaging.entity.OutboxEventJpaEntity;
import com.blogs.identity.infrastructure.messaging.repository.SpringDataOutboxEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class OutboxRelayJob {

    private static final int MAX_RETRIES = 5;

    private final SpringDataOutboxEventRepository outboxRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;

    @Value("${app.kafka.topics.user-events:identity.user-events}")
    private String userEventsTopic;

    @Scheduled(fixedDelay = 3000)
    @Transactional
    public void relayPendingEvents() {
        List<OutboxEventJpaEntity> pendingEvents = outboxRepository.findTop50ByStatusOrderByCreatedAtAsc("PENDING");
        for (OutboxEventJpaEntity event : pendingEvents) {
            try {
                kafkaTemplate.send(userEventsTopic, event.getAggregateId().toString(), event.getPayload()).get();
                event.setStatus("PUBLISHED");
                event.setPublishedAt(Instant.now());
            } catch (Exception e) {
                int retries = event.getRetryCount() + 1;
                event.setRetryCount(retries);
                if (retries >= MAX_RETRIES) {
                    event.setStatus("FAILED");
                }
                log.warn("Failed to publish outbox event id={}, retry={}/{}", event.getId(), retries, MAX_RETRIES, e);
            }
            outboxRepository.save(event);
        }
    }
}
