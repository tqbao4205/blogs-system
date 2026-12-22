package com.blogs.identity.application.command;

public record LoginCommand(
        String email,
        String password,
        String ipAddress,
        String userAgent
) {
}
