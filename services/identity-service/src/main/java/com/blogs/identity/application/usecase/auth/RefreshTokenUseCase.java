package com.blogs.identity.application.usecase.auth;

import com.blogs.identity.application.command.TokenResponse;
import com.blogs.identity.application.port.IdentityProviderPort;
import com.blogs.identity.domain.exception.InvalidCredentialsException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/** Use case làm mới access token từ refresh token. */
@Service
@RequiredArgsConstructor
public class RefreshTokenUseCase {

    private final IdentityProviderPort identityProviderPort;

    public TokenResponse execute(String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) {
            throw new InvalidCredentialsException();
        }
        return identityProviderPort.refreshToken(refreshToken);
    }
}
