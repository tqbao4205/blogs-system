package com.blogs.identity.shared.application.query;

import com.blogs.identity.shared.domain.model.UserAccount;

import java.util.Map;
import java.util.UUID;

public record ProfileResult(
        UUID userId,
        String email,
        String displayName,
        String role,
        boolean emailVerified,
        String bio,
        String avatarUrl,
        String slug,
        Map<String, String> socialLinks
) {
    /** Ánh xạ domain model UserAccount sang ProfileResult. */
    public static ProfileResult from(UserAccount user) {
        return new ProfileResult(
                user.getId(),
                user.getEmail().value(),
                user.getDisplayName(),
                user.getRole().toKeycloakRole(),
                user.isEmailVerified(),
                user.getBio(),
                user.getAvatarUrl(),
                user.getSlug(),
                user.getSocialLinks()
        );
    }
}
