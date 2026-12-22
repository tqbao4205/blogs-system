package com.blogs.common.outbox;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.autoconfigure.kafka.KafkaAutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.kafka.core.KafkaTemplate;

@AutoConfiguration(after = KafkaAutoConfiguration.class)
@EnableConfigurationProperties(OutboxProperties.class)
@EntityScan(basePackageClasses = OutboxEventJpaEntity.class)
@EnableJpaRepositories(basePackageClasses = SpringDataOutboxEventRepository.class)
public class CommonOutboxAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public OutboxService outboxService(
            SpringDataOutboxEventRepository outboxRepository,
            ObjectMapper objectMapper
    ) {
        return new OutboxService(outboxRepository, objectMapper);
    }

    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnBean(KafkaTemplate.class)
    public OutboxRelayJob outboxRelayJob(
            SpringDataOutboxEventRepository outboxRepository,
            KafkaTemplate<String, String> kafkaTemplate,
            OutboxProperties properties
    ) {
        return new OutboxRelayJob(outboxRepository, kafkaTemplate, properties);
    }
}
