package com.blogs.engagement.comments.infrastructure.identity;

import com.blogs.engagement.comments.application.port.AuthorProfilePort;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Adapter gọi batch API POST /api/v1/authors/batch bên identity-service
 * kết hợp cache Redis (TTL 5 phút) để giảm tải cross-service call.
 */
@Slf4j
@Component
public class CachedIdentityAuthorAdapter implements AuthorProfilePort {

    private static final String CACHE_PREFIX = "blogs:author-profile:";
    private static final Duration CACHE_TTL = Duration.ofMinutes(5);

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;
    private final RestClient restClient;

    public CachedIdentityAuthorAdapter(
            StringRedisTemplate redisTemplate,
            ObjectMapper objectMapper,
            @Value("${app.identity-service-url:http://localhost:8081}") String identityServiceUrl
    ) {
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
        this.restClient = RestClient.builder().baseUrl(identityServiceUrl).build();
    }

    /** Wrapper ánh xạ cấu trúc ApiResponse<Map<UUID, AuthorProfile>> từ identity-service. */
    private record BatchResponse(boolean success, Map<UUID, AuthorProfile> data) {
    }

    @Override
    public Map<UUID, AuthorProfile> getByIds(Collection<UUID> userIds) {
        Map<UUID, AuthorProfile> result = new HashMap<>();
        if (userIds == null || userIds.isEmpty()) {
            return result;
        }

        List<UUID> missingIds = new ArrayList<>();
        for (UUID id : userIds.stream().distinct().toList()) {
            try {
                String cached = redisTemplate.opsForValue().get(CACHE_PREFIX + id);
                if (cached != null) {
                    result.put(id, objectMapper.readValue(cached, AuthorProfile.class));
                } else {
                    missingIds.add(id);
                }
            } catch (Exception e) {
                missingIds.add(id);
            }
        }

        if (!missingIds.isEmpty()) {
            try {
                BatchResponse response = restClient.post()
                        .uri("/api/v1/authors/batch")
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(missingIds)
                        .retrieve()
                        .body(new ParameterizedTypeReference<>() {});

                if (response != null && response.data() != null) {
                    response.data().forEach((id, profile) -> {
                        result.put(id, profile);
                        try {
                            redisTemplate.opsForValue().set(
                                    CACHE_PREFIX + id,
                                    objectMapper.writeValueAsString(profile),
                                    CACHE_TTL
                            );
                        } catch (Exception ignored) {
                            // Bỏ qua lỗi ghi cache để không làm hỏng luồng đọc chính.
                        }
                    });
                }
            } catch (Exception e) {
                log.warn("Failed to batch fetch author profiles from identity-service: {}", e.getMessage());
            }
        }

        return result;
    }
}
