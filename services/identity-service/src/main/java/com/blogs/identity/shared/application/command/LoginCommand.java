package com.blogs.identity.shared.application.command;

public record LoginCommand(
        String email,
        String password,
        String ipAddress,
        String userAgent
) {
}
