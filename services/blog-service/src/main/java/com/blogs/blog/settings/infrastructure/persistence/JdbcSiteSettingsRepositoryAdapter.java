package com.blogs.blog.settings.infrastructure.persistence;

import com.blogs.blog.settings.domain.model.NavigationItem;
import com.blogs.blog.settings.domain.model.SiteSettings;
import com.blogs.blog.settings.domain.repository.SiteSettingsRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.util.List;

/**
 * Adapter JDBC lưu trữ singleton site_settings (JSONB cho primary/secondary navigation).
 */
@Repository
@RequiredArgsConstructor
public class JdbcSiteSettingsRepositoryAdapter implements SiteSettingsRepository {

    private static final TypeReference<List<NavigationItem>> NAV_LIST_TYPE = new TypeReference<>() {};

    private final JdbcTemplate jdbcTemplate;
    private final ObjectMapper objectMapper;

    @Override
    public SiteSettings get() {
        List<SiteSettings> rows = jdbcTemplate.query(
                """
                SELECT site_title, site_description, logo_url, cover_image_url, accent_color,
                       timezone, footer_text, comments_enabled, primary_navigation, secondary_navigation, updated_at
                FROM site_settings
                WHERE id = 1
                """,
                (rs, rowNum) -> {
                    Timestamp ts = rs.getTimestamp("updated_at");
                    return new SiteSettings(
                            rs.getString("site_title"),
                            rs.getString("site_description"),
                            rs.getString("logo_url"),
                            rs.getString("cover_image_url"),
                            rs.getString("accent_color"),
                            rs.getString("timezone"),
                            rs.getString("footer_text"),
                            rs.getBoolean("comments_enabled"),
                            parseNav(rs.getString("primary_navigation")),
                            parseNav(rs.getString("secondary_navigation")),
                            ts != null ? ts.toInstant() : null
                    );
                }
        );
        return rows.isEmpty() ? SiteSettings.defaults() : rows.get(0);
    }

    @Override
    public SiteSettings save(SiteSettings settings) {
        String primaryJson = toJson(settings.getPrimaryNavigation());
        String secondaryJson = toJson(settings.getSecondaryNavigation());
        jdbcTemplate.update(
                """
                INSERT INTO site_settings (
                    id, site_title, site_description, logo_url, cover_image_url, accent_color,
                    timezone, footer_text, comments_enabled, primary_navigation, secondary_navigation, updated_at
                )
                VALUES (1, ?, ?, ?, ?, ?, ?, ?, ?, CAST(? AS jsonb), CAST(? AS jsonb), ?)
                ON CONFLICT (id) DO UPDATE SET
                    site_title = EXCLUDED.site_title,
                    site_description = EXCLUDED.site_description,
                    logo_url = EXCLUDED.logo_url,
                    cover_image_url = EXCLUDED.cover_image_url,
                    accent_color = EXCLUDED.accent_color,
                    timezone = EXCLUDED.timezone,
                    footer_text = EXCLUDED.footer_text,
                    comments_enabled = EXCLUDED.comments_enabled,
                    primary_navigation = EXCLUDED.primary_navigation,
                    secondary_navigation = EXCLUDED.secondary_navigation,
                    updated_at = EXCLUDED.updated_at
                """,
                settings.getSiteTitle(),
                settings.getSiteDescription(),
                settings.getLogoUrl(),
                settings.getCoverImageUrl(),
                settings.getAccentColor(),
                settings.getTimezone(),
                settings.getFooterText(),
                settings.isCommentsEnabled(),
                primaryJson,
                secondaryJson,
                Timestamp.from(settings.getUpdatedAt())
        );
        return settings;
    }

    private List<NavigationItem> parseNav(String json) {
        if (json == null || json.isBlank()) {
            return List.of();
        }
        try {
            return objectMapper.readValue(json, NAV_LIST_TYPE);
        } catch (Exception e) {
            return List.of();
        }
    }

    private String toJson(List<NavigationItem> items) {
        try {
            return objectMapper.writeValueAsString(items);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to serialize navigation items", e);
        }
    }
}
