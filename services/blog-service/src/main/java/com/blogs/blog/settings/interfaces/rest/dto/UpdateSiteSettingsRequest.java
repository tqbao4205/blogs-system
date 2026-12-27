package com.blogs.blog.settings.interfaces.rest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateSiteSettingsRequest(
        @NotBlank @Size(max = 100) String siteTitle,
        @Size(max = 300) String siteDescription,
        @Size(max = 500) String logoUrl,
        @Size(max = 500) String coverImageUrl,
        @NotBlank @Pattern(regexp = "^#[0-9A-Fa-f]{6}$", message = "Accent color must be a valid hex code (#RRGGBB)") String accentColor,
        @NotBlank @Size(max = 64) String timezone,
        @Size(max = 200) String footerText,
        boolean commentsEnabled
) {
}
