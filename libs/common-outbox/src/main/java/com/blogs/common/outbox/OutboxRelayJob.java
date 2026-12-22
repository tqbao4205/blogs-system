package com.blogs.common.outbox;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Slf4j
@RequiredArgsConstructor
public class OutboxRelayJob {

    private final SpringDataOutboxEventRepository outboxRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final OutboxProperties properties;

    @Scheduled(fixedDelayString = "${app.outbox.relay-fixed-delay-ms:3000}")
    @Transactional
    public void relayPendingEvents() {
        List<OutboxEventJpaEntity> pendingEvents = outboxRepository.findTop50ByStatusOrderByCreatedAtAsc("PENDING");
        for (OutboxEventJpaEntity event : pendingEvents) {
            try {
                kafkaTemplate.send(properties.getTopic(), event.getAggregateId().toString(), event.getPayload()).get();
                event.setStatus("PUBLISHED");
                event.setPublishedAt(Instant.now());
            } catch (Exception e) {
                int retries = event.getRetryCount() + 1;
                event.setRetryCount(retries);
                if (retries >= properties.getMaxRetries()) {
                    event.setStatus("FAILED");
                }
                log.warn("Failed to publish outbox event id={}, retry={}/{}", event.getId(), retries, properties.getMaxRetries(), e);
            }
            outboxRepository.save(event);
        }
    }
}
