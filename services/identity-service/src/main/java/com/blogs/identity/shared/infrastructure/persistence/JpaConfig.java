package com.blogs.identity.shared.infrastructure.persistence;

import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/**
 * Tách cấu hình JPA khỏi IdentityServiceApplication để các @WebMvcTest
 * không bị load JPA repositories (tránh lỗi thiếu entityManagerFactory).
 */
@Configuration
@EntityScan(basePackages = {"com.blogs.identity", "com.blogs.common.outbox"})
@EnableJpaRepositories(basePackages = {"com.blogs.identity"})
public class JpaConfig {
}
