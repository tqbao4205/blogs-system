package com.blogs.identity.shared.application.command;

import java.time.Duration;
import java.util.UUID;

public record LogoutCommand(
        UUID userId,
        String accessTokenJti,
        Duration remainingTokenTtl,
        boolean allDevices
) {
}
