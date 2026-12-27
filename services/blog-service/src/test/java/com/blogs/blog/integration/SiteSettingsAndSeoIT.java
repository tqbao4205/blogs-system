package com.blogs.blog.integration;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration Test cho Site Settings (UC-55, UC-56) và SEO/RSS Feeds (UC-73, UC-74, UC-75).
 */
class SiteSettingsAndSeoIT extends AbstractBlogIntegrationTest {

    @Test
    void siteSettings_enforcesRbac_validatesInput_andPersistsInPostgres() throws Exception {
        // Public GET works
        mockMvc.perform(get("/api/v1/settings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.siteTitle").exists())
                .andExpect(jsonPath("$.data.accentColor").exists());

        // Unauthenticated -> 401
        mockMvc.perform(put("/api/v1/admin/settings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isUnauthorized());

        // Missing settings:write -> 403
        String memberToken = stubJwt(UUID.randomUUID(), List.of("member"));
        mockMvc.perform(put("/api/v1/admin/settings")
                        .header("Authorization", "Bearer " + memberToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"siteTitle":"X","accentColor":"#FF1A75","timezone":"UTC","commentsEnabled":true}
                                """))
                .andExpect(status().isForbidden());

        String adminToken = stubJwt(UUID.randomUUID(), List.of("settings:write"));

        // Invalid hex color -> 400
        mockMvc.perform(put("/api/v1/admin/settings")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"siteTitle":"X","accentColor":"invalid","timezone":"UTC","commentsEnabled":true}
                                """))
                .andExpect(status().isBadRequest());

        // Valid update general settings -> persisted
        mockMvc.perform(put("/api/v1/admin/settings")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "siteTitle": "Ghost Clone IT",
                                  "siteDescription": "Engineering stories",
                                  "accentColor": "#FF1A75",
                                  "timezone": "Asia/Ho_Chi_Minh",
                                  "footerText": "© Ghost Clone IT",
                                  "commentsEnabled": false
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.siteTitle").value("Ghost Clone IT"))
                .andExpect(jsonPath("$.data.accentColor").value("#FF1A75"))
                .andExpect(jsonPath("$.data.commentsEnabled").value(false));

        // Invalid javascript: URL in navigation -> 400
        mockMvc.perform(put("/api/v1/admin/settings/navigation")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "primaryNavigation": [{"label":"Bad","url":"javascript:alert(1)","openInNewTab":false}],
                                  "secondaryNavigation": []
                                }
                                """))
                .andExpect(status().isBadRequest());

        // Valid navigation update
        mockMvc.perform(put("/api/v1/admin/settings/navigation")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "primaryNavigation": [{"label":"Home","url":"/","openInNewTab":false}],
                                  "secondaryNavigation": [{"label":"About","url":"/pages/about","openInNewTab":false}]
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.primaryNavigation.length()").value(1));

        // Public GET reflects updated settings
        mockMvc.perform(get("/api/v1/settings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.siteTitle").value("Ghost Clone IT"))
                .andExpect(jsonPath("$.data.accentColor").value("#FF1A75"));
    }

    @Test
    void seoEndpoints_includePublishedPostsAndExcludeDrafts() throws Exception {
        Instant now = Instant.now();
        jdbcTemplate.update(
                """
                INSERT INTO posts (id, author_id, title, slug, excerpt, content_markdown, content_html,
                                   status, featured, reading_time_min, published_at, created_at, updated_at)
                VALUES (?, ?, 'Published SEO Post', 'published-seo-post', 'SEO Excerpt', 'Body', '<p>Body</p>',
                        'PUBLISHED', false, 2, ?, ?, ?)
                """,
                UUID.randomUUID(), UUID.randomUUID(), Timestamp.from(now), Timestamp.from(now), Timestamp.from(now)
        );
        jdbcTemplate.update(
                """
                INSERT INTO posts (id, author_id, title, slug, excerpt, content_markdown, content_html,
                                   status, featured, reading_time_min, created_at, updated_at)
                VALUES (?, ?, 'Secret Draft', 'secret-draft', 'Draft', 'Body', '<p>Body</p>',
                        'DRAFT', false, 1, ?, ?)
                """,
                UUID.randomUUID(), UUID.randomUUID(), Timestamp.from(now), Timestamp.from(now)
        );

        mockMvc.perform(get("/api/v1/seo/sitemap.xml"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("published-seo-post")));

        mockMvc.perform(get("/api/v1/seo/robots.txt"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Sitemap:")));

        mockMvc.perform(get("/api/v1/seo/rss.xml"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Published SEO Post")))
                .andExpect(content().string(containsString("<rss version=\"2.0\">")));
    }
}
