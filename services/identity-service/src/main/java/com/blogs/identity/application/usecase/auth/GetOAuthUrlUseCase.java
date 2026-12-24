package com.blogs.identity.application.usecase.auth;

import com.blogs.identity.application.port.IdentityProviderPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Set;

/** Use case tạo URL đăng nhập OAuth (Google / GitHub) qua Keycloak. */
@Service
@RequiredArgsConstructor
public class GetOAuthUrlUseCase {

    private static final Set<String> ALLOWED_OAUTH_PROVIDERS = Set.of("google", "github");
    private final IdentityProviderPort identityProviderPort;

    public String execute(String provider, String redirectUri) {
        String normalized = provider == null ? "" : provider.trim().toLowerCase();
        if (!ALLOWED_OAUTH_PROVIDERS.contains(normalized)) {
            throw new IllegalArgumentException("Unsupported OAuth provider: " + provider);
        }
        return identityProviderPort.buildOAuthAuthorizeUrl(normalized, redirectUri);
    }
}
