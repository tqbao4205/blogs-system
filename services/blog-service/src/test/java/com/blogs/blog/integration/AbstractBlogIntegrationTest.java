package com.blogs.blog.integration;

import com.blogs.blog.media.application.port.MediaStoragePort;
import com.blogs.common.storage.ObjectStorageService;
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
 * Lớp cơ sở cho toàn bộ Integration Test của blog-service.
 * Sử dụng Singleton Container Pattern (PostgreSQL 16 + Redis 7), tắt scheduler tự động
 * và mock các dịch vụ ngoài (MinIO, Keycloak JWKS, Kafka).
 */
@SpringBootTest
@AutoConfigureMockMvc
public abstract class AbstractBlogIntegrationTest {

    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("blog_test_db")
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
        // Tắt scheduler tự động để chủ động gọi job trong test (deterministic).
        registry.add("spring.task.scheduling.enabled", () -> "false");
        // Đặt giới hạn 3 revisions để dễ test auto-pruning nhanh.
        registry.add("app.posts.max-revisions", () -> "3");
        registry.add("spring.kafka.bootstrap-servers", () -> "localhost:19092");
    }

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected JdbcTemplate jdbcTemplate;

    @Autowired
    protected StringRedisTemplate redisTemplate;

    @MockitoBean
    protected MediaStoragePort mediaStoragePort;

    @MockitoBean
    protected ObjectStorageService objectStorageService;

    @MockitoBean
    protected JwtDecoder jwtDecoder;

    @MockitoBean
    protected KafkaTemplate<String, String> kafkaTemplate;

    @BeforeEach
    void resetState() {
        jdbcTemplate.execute("TRUNCATE TABLE outbox_events, post_tags, post_revisions, media_assets, posts, pages, tags CASCADE");
        redisTemplate.execute((RedisConnection connection) -> {
            connection.serverCommands().flushDb();
            return null;
        });
    }

    protected String stubJwt(UUID userId, List<String> authorities) {
        String token = "tok-" + UUID.randomUUID();
        Jwt jwt = Jwt.withTokenValue(token)
                .header("alg", "RS256")
                .subject(userId.toString())
                .jti("jti-" + UUID.randomUUID())
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(300))
                .claim("realm_access", Map.of("roles", authorities))
                .build();
        when(jwtDecoder.decode(token)).thenReturn(jwt);
        return token;
    }
}
