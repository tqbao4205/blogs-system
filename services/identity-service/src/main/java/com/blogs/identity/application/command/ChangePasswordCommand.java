package com.blogs.identity.application.command;

import java.util.UUID;

public record ChangePasswordCommand(
        UUID userId,
        String newPassword,
        String ipAddress,
        String userAgent
) {
}
