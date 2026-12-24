package com.blogs.identity.shared.application.query;

import java.time.Instant;
import java.util.UUID;

public record AdminUserSummary(
        UUID id,
        String email,
        String displayName,
        String role,
        String status,
        boolean emailVerified,
        Instant lastLoginAt,
        Instant createdAt
) {
}
