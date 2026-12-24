package com.blogs.identity.shared.application.command;

import java.io.InputStream;
import java.util.UUID;

public record UpdateProfileCommand(
        UUID userId,
        String displayName,
        String bio,
        InputStream avatarStream,
        String avatarContentType,
        long avatarSize,
        String avatarExtension
) {
    public boolean hasNewAvatar() {
        return avatarStream != null && avatarSize > 0;
    }
}
