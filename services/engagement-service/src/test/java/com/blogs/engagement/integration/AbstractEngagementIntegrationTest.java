package com.blogs.engagement.integration;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.mockito.Mockito.when;

/**
 * Lớp cơ sở cho Integration Test của engagement-service.
 * Dùng Singleton Testcontainers (PostgreSQL 16 + Redis 7), tắt scheduler & Kafka auto-startup,
 * và stub JwtDecoder + KafkaTemplate để kiểm thử toàn bộ luồng persistence/outbox/security thật.
 */
@SpringBootTest
@AutoConfigureMockMvc
public abstract class AbstractEngagementIntegrationTest {

    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("engagement_test_db")
            .withUsername("postgres")
            .withPassword("postgres");

    static final GenericContainer<?> REDIS = new GenericContainer<>(DockerImageName.parse("redis:7-alpine"))
            .withExposedPorts(6379);

    static {
        POSTGRES.start();
        REDIS.start();
    }

    @DynamicPropertySource
    static void registerContainerProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
        registry.add("spring.data.redis.host", REDIS::getHost);
        registry.add("spring.data.redis.port", () -> REDIS.getMappedPort(6379));
        registry.add("spring.task.scheduling.enabled", () -> "false");
        registry.add("spring.kafka.listener.auto-startup", () -> "false");
        registry.add("spring.kafka.bootstrap-servers", () -> "localhost:19092");
    }

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected JdbcTemplate jdbcTemplate;

    @Autowired
    protected StringRedisTemplate redisTemplate;

    @MockitoBean
    protected JwtDecoder jwtDecoder;

    @MockitoBean
    protected KafkaTemplate<String, String> kafkaTemplate;

    @BeforeEach
    void resetState() {
        jdbcTemplate.execute(
                "TRUNCATE TABLE outbox_events, comment_reports, comments, bookmarks, " +
                "newsletter_subscribers, newsletter_campaigns, post_views, author_profiles CASCADE"
        );
        redisTemplate.execute((RedisConnection connection) -> {
            connection.serverCommands().flushDb();
            return null;
        });
    }

    protected String stubJwt(UUID userId, String email, List<String> authorities) {
        String token = "it-token-" + userId;
        Jwt jwt = new Jwt(
                token,
                Instant.now(),
                Instant.now().plusSeconds(3600),
                Map.of("alg", "none"),
                Map.of(
                        "sub", userId.toString(),
                        "email", email,
                        "realm_access", Map.of("roles", authorities)
                )
        );
        when(jwtDecoder.decode(token)).thenReturn(jwt);
        return token;
    }
}
