package com.blogs.identity.application.command;

public record RegisterMemberCommand(
        String displayName,
        String email,
        String password
) {
}
