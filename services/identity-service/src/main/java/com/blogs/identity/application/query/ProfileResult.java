package com.blogs.identity.application.query;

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
}
