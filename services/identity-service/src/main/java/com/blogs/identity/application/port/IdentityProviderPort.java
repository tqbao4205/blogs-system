package com.blogs.identity.application.port;

import com.blogs.identity.domain.model.Email;
import com.blogs.identity.domain.model.Role;

import java.util.UUID;

public interface IdentityProviderPort {
    UUID createUser(Email email, String displayName, String rawPassword, Role role);

    boolean existsByEmail(Email email);

    void sendVerifyEmail(UUID userId);

    void revokeSessions(UUID userId, boolean allDevices);

    void changePassword(UUID userId, String newPassword);
}
