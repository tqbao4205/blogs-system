package com.blogs.identity.shared.application.query;

import java.util.Map;

public record PublicAuthorResult(
        String displayName,
        String slug,
        String bio,
        String avatarUrl,
        Map<String, String> socialLinks
) {
}
