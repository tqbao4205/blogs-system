package com.blogs.engagement.integration;

import com.blogs.engagement.newsletter.infrastructure.messaging.PostPublishedNewsletterListener;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration Test toàn diện cho Newsletter (UC-27, UC-28, UC-29, UC-66, UC-67, UC-68, UC-72)
 * chạy trên PostgreSQL 16 + Flyway + Outbox + Spring Security thật.
 */
class NewsletterIT extends AbstractEngagementIntegrationTest {

    @Autowired
    private PostPublishedNewsletterListener postPublishedNewsletterListener;

    @Test
    void doubleOptIn_subscribeConfirmUnsubscribeAndResubscribe_persistsInPostgresAndOutbox() throws Exception {
        // UC-27: Subscribe công khai -> PENDING + outbox NEWSLETTER_CONFIRM_REQUESTED
        mockMvc.perform(post("/api/v1/newsletter/subscribe")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"Reader@Example.COM\"}"))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.data.email").value("reader@example.com"))
                .andExpect(jsonPath("$.data.status").value("PENDING"));

        String confirmToken = jdbcTemplate.queryForObject(
                "SELECT confirm_token FROM newsletter_subscribers WHERE email = 'reader@example.com'",
                String.class
        );
        String unsubToken = jdbcTemplate.queryForObject(
                "SELECT unsub_token FROM newsletter_subscribers WHERE email = 'reader@example.com'",
                String.class
        );
        Integer outboxCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM outbox_events WHERE event_type = 'NEWSLETTER_CONFIRM_REQUESTED'",
                Integer.class
        );
        assertThat(outboxCount).isEqualTo(1);

        // UC-28: Confirm bằng token -> ACTIVE
        mockMvc.perform(get("/api/v1/newsletter/confirm").param("token", confirmToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("ACTIVE"))
                .andExpect(jsonPath("$.data.confirmedAt").isNotEmpty());

        // UC-29: Unsubscribe bằng token -> UNSUBSCRIBED
        mockMvc.perform(post("/api/v1/newsletter/unsubscribe").param("token", unsubToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("UNSUBSCRIBED"));

        // Re-subscribe sau khi hủy -> xoay confirmToken mới & về PENDING
        mockMvc.perform(post("/api/v1/newsletter/subscribe")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"reader@example.com\"}"))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.data.status").value("PENDING"));

        String rotatedConfirmToken = jdbcTemplate.queryForObject(
                "SELECT confirm_token FROM newsletter_subscribers WHERE email = 'reader@example.com'",
                String.class
        );
        assertThat(rotatedConfirmToken).isNotEqualTo(confirmToken);
    }

    @Test
    void adminEndpoints_enforceNewsletterManageAuthority() throws Exception {
        mockMvc.perform(get("/api/v1/admin/newsletter/subscribers"))
                .andExpect(status().isUnauthorized());

        String memberToken = stubJwt(UUID.randomUUID(), "member@blogs.local", List.of("member"));
        mockMvc.perform(get("/api/v1/admin/newsletter/subscribers")
                        .header("Authorization", "Bearer " + memberToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void sendCampaign_batches55ActiveSubscribersAndSkipsPending() throws Exception {
        String adminToken = stubJwt(UUID.randomUUID(), "admin@blogs.local", List.of("newsletter:manage"));
        Instant now = Instant.now();

        // Seed 55 ACTIVE + 5 PENDING subscribers để kiểm chứng vòng lặp batch size = 50
        for (int i = 0; i < 55; i++) {
            jdbcTemplate.update(
                    "INSERT INTO newsletter_subscribers (id, email, status, confirm_token, unsub_token, created_at, confirmed_at) " +
                    "VALUES (?, ?, 'ACTIVE', ?, ?, ?, ?)",
                    UUID.randomUUID(), "active" + i + "@example.com", "ct-" + i, "ut-" + i,
                    Timestamp.from(now.plusMillis(i)), Timestamp.from(now)
            );
        }
        for (int i = 0; i < 5; i++) {
            jdbcTemplate.update(
                    "INSERT INTO newsletter_subscribers (id, email, status, confirm_token, unsub_token, created_at) " +
                    "VALUES (?, ?, 'PENDING', ?, ?, ?)",
                    UUID.randomUUID(), "pending" + i + "@example.com", "pct-" + i, "put-" + i,
                    Timestamp.from(now)
            );
        }

        // UC-66: Lọc ACTIVE trả về đúng 55
        mockMvc.perform(get("/api/v1/admin/newsletter/subscribers")
                        .param("status", "ACTIVE")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(55));

        // UC-72: Gửi campaign -> 55 NEWSLETTER_DELIVERY_REQUESTED trong outbox_events
        mockMvc.perform(post("/api/v1/admin/newsletter/campaigns")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"subject\":\"Batch 55 Digest\",\"postSlug\":\"batch-55\",\"excerpt\":\"Summary\"}"))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.data.status").value("SENT"))
                .andExpect(jsonPath("$.data.sentCount").value(55));

        Integer deliveryEvents = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM outbox_events WHERE event_type = 'NEWSLETTER_DELIVERY_REQUESTED'",
                Integer.class
        );
        assertThat(deliveryEvents).isEqualTo(55);

        // UC-67: Lịch sử campaigns có 1 bản ghi SENT
        mockMvc.perform(get("/api/v1/admin/newsletter/campaigns")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].subject").value("Batch 55 Digest"));
    }

    @Test
    void retryCampaign_andAutoPostPublishedListener_workEndToEnd() throws Exception {
        String adminToken = stubJwt(UUID.randomUUID(), "admin@blogs.local", List.of("newsletter:manage"));
        Instant now = Instant.now();

        jdbcTemplate.update(
                "INSERT INTO newsletter_subscribers (id, email, status, confirm_token, unsub_token, created_at, confirmed_at) " +
                "VALUES (?, 'sub@example.com', 'ACTIVE', 'ct-sub', 'ut-sub', ?, ?)",
                UUID.randomUUID(), Timestamp.from(now), Timestamp.from(now)
        );

        UUID failedCampaignId = UUID.randomUUID();
        jdbcTemplate.update(
                "INSERT INTO newsletter_campaigns (id, post_id, subject, status, sent_count, failed_count, created_at) " +
                "VALUES (?, NULL, 'Failed Issue', 'FAILED', 0, 1, ?)",
                failedCampaignId, Timestamp.from(now)
        );

        // UC-68: Retry campaign FAILED -> SENT
        mockMvc.perform(post("/api/v1/admin/newsletter/campaigns/{id}/retry", failedCampaignId)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.data.status").value("SENT"))
                .andExpect(jsonPath("$.data.sentCount").value(1));

        // Retry campaign đã SENT -> 400 Bad Request
        mockMvc.perform(post("/api/v1/admin/newsletter/campaigns/{id}/retry", failedCampaignId)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isBadRequest());

        // UC-72 Auto-trigger từ POST_PUBLISHED listener -> tạo thêm 1 campaign SENT
        UUID postId = UUID.randomUUID();
        postPublishedNewsletterListener.onPostEvent("""
                {
                  "eventType": "POST_PUBLISHED",
                  "payload": {
                    "postId": "%s",
                    "title": "Published Post Newsletter",
                    "slug": "published-post-newsletter",
                    "excerpt": "Excerpt"
                  }
                }
                """.formatted(postId));

        Integer sentCampaigns = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM newsletter_campaigns WHERE status = 'SENT'",
                Integer.class
        );
        assertThat(sentCampaigns).isEqualTo(2);
    }
}
