package com.blogs.engagement.integration;

import com.blogs.engagement.analytics.application.usecase.FlushPostViewsUseCase;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration Test cho Analytics & View Tracking (UC-69, UC-70)
 * chạy trên PostgreSQL 16 + Flyway V3 + Redis 7 thật.
 */
class AnalyticsIT extends AbstractEngagementIntegrationTest {

    @Autowired
    private FlushPostViewsUseCase flushPostViewsUseCase;

    @Test
    void trackPostView_dedupsWithin30Minutes_flushesToPostgres_andServesAdminDashboard() throws Exception {
        UUID postId = UUID.randomUUID();

        // 1. Bot bị bỏ qua, trả 204
        mockMvc.perform(post("/api/v1/analytics/posts/{postId}/view", postId)
                        .header("User-Agent", "Googlebot/2.1"))
                .andExpect(status().isNoContent());

        // 2. Cùng 1 viewer gửi 2 lần -> chỉ tính 1 view
        mockMvc.perform(post("/api/v1/analytics/posts/{postId}/view", postId)
                        .header("User-Agent", "Mozilla/5.0")
                        .header("X-Forwarded-For", "203.0.113.10"))
                .andExpect(status().isNoContent());
        mockMvc.perform(post("/api/v1/analytics/posts/{postId}/view", postId)
                        .header("User-Agent", "Mozilla/5.0")
                        .header("X-Forwarded-For", "203.0.113.10"))
                .andExpect(status().isNoContent());

        // 3. Viewer khác IP -> tăng thành 2 views trong Redis buffer
        mockMvc.perform(post("/api/v1/analytics/posts/{postId}/view", postId)
                        .header("User-Agent", "Mozilla/5.0")
                        .header("X-Forwarded-For", "203.0.113.11"))
                .andExpect(status().isNoContent());

        // 4. Trước khi flush, Admin vẫn thấy 2 views real-time từ Redis buffer
        String adminToken = stubJwt(UUID.randomUUID(), "admin@blogs.local", List.of("analytics:read"));
        mockMvc.perform(get("/api/v1/admin/analytics")
                        .param("range", "7d")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalViews").value(2))
                .andExpect(jsonPath("$.data.dailyViews.length()").value(7))
                .andExpect(jsonPath("$.data.topPosts[0].postId").value(postId.toString()))
                .andExpect(jsonPath("$.data.topPosts[0].views").value(2));

        // 5. Flush xuống post_views_daily -> ghi 2 views vào Postgres
        int flushed = flushPostViewsUseCase.execute();
        assertThat(flushed).isEqualTo(2);

        Long dbViews = jdbcTemplate.queryForObject(
                "SELECT view_count FROM post_views_daily WHERE post_id = ? AND viewed_date = ?",
                Long.class,
                postId,
                java.sql.Date.valueOf(LocalDate.now(ZoneOffset.UTC))
        );
        assertThat(dbViews).isEqualTo(2L);

        // 6. Thêm 1 viewer mới rồi flush lần 2 -> cộng dồn thành 3 views (ON CONFLICT DO UPDATE)
        mockMvc.perform(post("/api/v1/analytics/posts/{postId}/view", postId)
                        .header("User-Agent", "Mozilla/5.0")
                        .header("X-Forwarded-For", "203.0.113.12"))
                .andExpect(status().isNoContent());
        flushPostViewsUseCase.execute();

        Long accumulated = jdbcTemplate.queryForObject(
                "SELECT view_count FROM post_views_daily WHERE post_id = ?",
                Long.class,
                postId
        );
        assertThat(accumulated).isEqualTo(3L);
    }

    @Test
    void adminAnalytics_enforcesAuthority() throws Exception {
        mockMvc.perform(get("/api/v1/admin/analytics"))
                .andExpect(status().isUnauthorized());

        String memberToken = stubJwt(UUID.randomUUID(), "member@blogs.local", List.of("member"));
        mockMvc.perform(get("/api/v1/admin/analytics")
                        .header("Authorization", "Bearer " + memberToken))
                .andExpect(status().isForbidden());
    }
}
