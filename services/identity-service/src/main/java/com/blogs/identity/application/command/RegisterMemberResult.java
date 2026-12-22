package com.blogs.identity.application.command;

import java.util.UUID;

public record RegisterMemberResult(
        UUID userId,
        String email,
        String displayName,
        String role,
        boolean emailVerified
) {
}
