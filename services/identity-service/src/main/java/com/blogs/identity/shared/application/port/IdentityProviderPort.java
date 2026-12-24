package com.blogs.identity.shared.application.port;

import com.blogs.identity.shared.application.command.TokenResponse;
import com.blogs.identity.shared.domain.model.Email;
import com.blogs.identity.shared.domain.model.Role;

import java.util.UUID;

public interface IdentityProviderPort {
    UUID createUser(Email email, String displayName, String rawPassword, Role role);

    TokenResponse login(Email email, String password);

    TokenResponse refreshToken(String refreshToken);

    String buildOAuthAuthorizeUrl(String provider, String redirectUri);

    boolean existsByEmail(Email email);

    void sendVerifyEmail(UUID userId);

    void revokeSessions(UUID userId, boolean allDevices);

    void changePassword(UUID userId, String newPassword);

    void setUserEnabled(UUID userId, boolean enabled);
}
