package com.blogs.blog.settings.interfaces.rest.dto;

import com.blogs.blog.settings.domain.model.NavigationItem;
import com.blogs.blog.settings.domain.model.SiteSettings;

import java.time.Instant;
import java.util.List;

public record SiteSettingsResponse(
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
    public static SiteSettingsResponse from(SiteSettings s) {
        return new SiteSettingsResponse(
                s.getSiteTitle(),
                s.getSiteDescription(),
                s.getLogoUrl(),
                s.getCoverImageUrl(),
                s.getAccentColor(),
                s.getTimezone(),
                s.getFooterText(),
                s.isCommentsEnabled(),
                s.getPrimaryNavigation(),
                s.getSecondaryNavigation(),
                s.getUpdatedAt()
        );
    }
}
