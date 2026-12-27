package com.blogs.blog.settings.domain.model;

import java.time.Instant;
import java.time.ZoneId;
import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Aggregate root singleton đại diện cho cấu hình thương hiệu và điều hướng của toàn blog (UC-55, UC-56).
 */
public final class SiteSettings {

    private static final Pattern HEX_COLOR = Pattern.compile("^#[0-9A-Fa-f]{6}$");

    private final String siteTitle;
    private final String siteDescription;
    private final String logoUrl;
    private final String coverImageUrl;
    private final String accentColor;
    private final String timezone;
    private final String footerText;
    private final boolean commentsEnabled;
    private final List<NavigationItem> primaryNavigation;
    private final List<NavigationItem> secondaryNavigation;
    private final Instant updatedAt;

    public SiteSettings(
            String siteTitle,
            String siteDescription,
            String logoUrl,
            String coverImageUrl,
            String accentColor,
            String timezone,
            String footerText,
            boolean commentsEnabled,
            List<NavigationItem> primaryNavigation,
            List<NavigationItem> secondaryNavigation,
            Instant updatedAt
    ) {
        String title = trimOrEmpty(siteTitle);
        if (title.isEmpty() || title.length() > 100) {
            throw new IllegalArgumentException("Site title must be between 1 and 100 characters");
        }
        String description = trimOrEmpty(siteDescription);
        if (description.length() > 300) {
            throw new IllegalArgumentException("Site description must not exceed 300 characters");
        }
        String normalizedLogo = normalizeOptionalUrl(logoUrl, "Logo URL");
        String normalizedCover = normalizeOptionalUrl(coverImageUrl, "Cover image URL");

        String color = trimOrEmpty(accentColor);
        if (!HEX_COLOR.matcher(color).matches()) {
            throw new IllegalArgumentException("Accent color must be a valid hex code (#RRGGBB)");
        }
        String tz = trimOrEmpty(timezone);
        try {
            ZoneId.of(tz);
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid IANA timezone: " + tz);
        }
        String footer = trimOrEmpty(footerText);
        if (footer.length() > 200) {
            throw new IllegalArgumentException("Footer text must not exceed 200 characters");
        }
        List<NavigationItem> primary = primaryNavigation == null ? List.of() : List.copyOf(primaryNavigation);
        List<NavigationItem> secondary = secondaryNavigation == null ? List.of() : List.copyOf(secondaryNavigation);
        if (primary.size() > 10) {
            throw new IllegalArgumentException("Primary navigation must not exceed 10 items");
        }
        if (secondary.size() > 12) {
            throw new IllegalArgumentException("Secondary navigation must not exceed 12 items");
        }

        this.siteTitle = title;
        this.siteDescription = description;
        this.logoUrl = normalizedLogo;
        this.coverImageUrl = normalizedCover;
        this.accentColor = color.toUpperCase();
        this.timezone = tz;
        this.footerText = footer;
        this.commentsEnabled = commentsEnabled;
        this.primaryNavigation = primary;
        this.secondaryNavigation = secondary;
        this.updatedAt = Objects.requireNonNullElseGet(updatedAt, Instant::now);
    }

    /**
     * Cấu hình mặc định an toàn nếu chưa có dữ liệu.
     */
    public static SiteSettings defaults() {
        return new SiteSettings(
                "Blogs System",
                "Stories, ideas, and engineering insights.",
                null,
                null,
                "#15171A",
                "Asia/Ho_Chi_Minh",
                "© Blogs System. Powered by Ghost-inspired architecture.",
                true,
                List.of(
                        new NavigationItem("Home", "/", false),
                        new NavigationItem("About", "/pages/about", false)
                ),
                List.of(
                        new NavigationItem("About", "/pages/about", false),
                        new NavigationItem("Contact", "/pages/contact", false),
                        new NavigationItem("Privacy Policy", "/pages/privacy", false)
                ),
                Instant.now()
        );
    }

    /** UC-55: Cập nhật thông tin chung & màu nhấn thương hiệu. */
    public SiteSettings updateGeneral(
            String siteTitle,
            String siteDescription,
            String logoUrl,
            String coverImageUrl,
            String accentColor,
            String timezone,
            String footerText,
            boolean commentsEnabled
    ) {
        return new SiteSettings(
                siteTitle,
                siteDescription,
                logoUrl,
                coverImageUrl,
                accentColor,
                timezone,
                footerText,
                commentsEnabled,
                this.primaryNavigation,
                this.secondaryNavigation,
                Instant.now()
        );
    }

    /** UC-56: Cập nhật menu điều hướng Header & Footer. */
    public SiteSettings updateNavigation(
            List<NavigationItem> primaryNavigation,
            List<NavigationItem> secondaryNavigation
    ) {
        return new SiteSettings(
                this.siteTitle,
                this.siteDescription,
                this.logoUrl,
                this.coverImageUrl,
                this.accentColor,
                this.timezone,
                this.footerText,
                this.commentsEnabled,
                primaryNavigation,
                secondaryNavigation,
                Instant.now()
        );
    }

    private static String trimOrEmpty(String value) {
        return value == null ? "" : value.trim();
    }

    private static String normalizeOptionalUrl(String url, String fieldName) {
        String trimmed = trimOrEmpty(url);
        if (trimmed.isEmpty()) {
            return null;
        }
        if (!NavigationItem.isSafeUrl(trimmed)) {
            throw new IllegalArgumentException(fieldName + " must start with '/', 'http://', or 'https://'");
        }
        return trimmed;
    }

    public String getSiteTitle() { return siteTitle; }
    public String getSiteDescription() { return siteDescription; }
    public String getLogoUrl() { return logoUrl; }
    public String getCoverImageUrl() { return coverImageUrl; }
    public String getAccentColor() { return accentColor; }
    public String getTimezone() { return timezone; }
    public String getFooterText() { return footerText; }
    public boolean isCommentsEnabled() { return commentsEnabled; }
    public List<NavigationItem> getPrimaryNavigation() { return primaryNavigation; }
    public List<NavigationItem> getSecondaryNavigation() { return secondaryNavigation; }
    public Instant getUpdatedAt() { return updatedAt; }
}
