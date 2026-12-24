package com.blogs.identity.shared.application.command;

public record RegisterMemberCommand(
        String displayName,
        String email,
        String password
) {
}
