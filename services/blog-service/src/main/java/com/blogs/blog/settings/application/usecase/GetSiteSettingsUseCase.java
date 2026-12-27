package com.blogs.blog.settings.application.usecase;

import com.blogs.blog.settings.domain.model.SiteSettings;
import com.blogs.blog.settings.domain.repository.SiteSettingsRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;

/**
 * Lấy cấu hình chung của site (có cache Redis TTL 5 phút, fail-open nếu Redis lỗi).
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class GetSiteSettingsUseCase {

    public static final String CACHE_KEY = "blogs:site:settings";
    private static final Duration CACHE_TTL = Duration.ofMinutes(5);

    private final SiteSettingsRepository siteSettingsRepository;
    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    @Transactional(readOnly = true)
    public SiteSettings execute() {
        try {
            String cached = redisTemplate.opsForValue().get(CACHE_KEY);
            if (cached != null && !cached.isBlank()) {
                return objectMapper.readValue(cached, SiteSettings.class);
            }
        } catch (Exception e) {
            log.warn("Failed to read site settings cache: {}", e.getMessage());
        }

        SiteSettings settings = siteSettingsRepository.get();
        try {
            redisTemplate.opsForValue().set(CACHE_KEY, objectMapper.writeValueAsString(settings), CACHE_TTL);
        } catch (Exception e) {
            log.warn("Failed to write site settings cache: {}", e.getMessage());
        }
        return settings;
    }

    public void evictCache() {
        try {
            redisTemplate.delete(CACHE_KEY);
        } catch (Exception e) {
            log.warn("Failed to evict site settings cache: {}", e.getMessage());
        }
    }
}
