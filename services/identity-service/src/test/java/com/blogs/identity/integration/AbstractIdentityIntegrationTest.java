package com.blogs.identity.integration;

import com.blogs.common.storage.ObjectStorageService;
import com.blogs.identity.shared.application.port.IdentityProviderPort;
import org.junit.jupiter.api.BeforeEach;
import org.keycloak.admin.client.Keycloak;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

/**
 * Lớp cơ sở cho toàn bộ Integration Test của identity-service.
 * Sử dụng Singleton Container Pattern (PostgreSQL 16 + Redis 7) để khởi động 1 lần duy nhất cho cả suite.
 * Các dịch vụ ngoài nặng (Keycloak, MinIO, Kafka broker) được mock bằng @MockitoBean.
 */
@SpringBootTest
@AutoConfigureMockMvc
public abstract class AbstractIdentityIntegrationTest {

    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("identity_test_db")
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
        // Tắt scheduler để OutboxRelayJob không tự quét và gửi Kafka trong lúc assert bảng outbox_events.
        registry.add("spring.task.scheduling.enabled", () -> "false");
        registry.add("spring.kafka.bootstrap-servers", () -> "localhost:19092");
    }

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected JdbcTemplate jdbcTemplate;

    @Autowired
    protected StringRedisTemplate redisTemplate;

    @MockitoBean
    protected IdentityProviderPort identityProviderPort;

    @MockitoBean
    protected Keycloak keycloak;

    @MockitoBean
    protected ObjectStorageService objectStorageService;

    @MockitoBean
    protected JwtDecoder jwtDecoder;

    @MockitoBean
    protected KafkaTemplate<String, String> kafkaTemplate;

    /**
     * Dọn sạch các bảng DB và flush Redis trước mỗi test để đảm bảo tính độc lập tuyệt đối.
     */
    @BeforeEach
    void resetState() {
        jdbcTemplate.execute("TRUNCATE TABLE outbox_events, audit_logs, users CASCADE");
        redisTemplate.execute((RedisConnection connection) -> {
            connection.serverCommands().flushDb();
            return null;
        });
    }
}
