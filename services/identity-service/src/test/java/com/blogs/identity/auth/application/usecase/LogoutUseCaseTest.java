package com.blogs.identity.auth.application.usecase;

import com.blogs.common.redis.TokenDenylistService;
import com.blogs.identity.shared.application.command.LogoutCommand;
import com.blogs.identity.shared.application.port.IdentityProviderPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Duration;
import java.util.UUID;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class LogoutUseCaseTest {

    @Mock
    private IdentityProviderPort identityProviderPort;
    @Mock
    private TokenDenylistService tokenDenylistService;

    @InjectMocks
    private LogoutUseCase useCase;

    @Test
    void revokesSessionsAndDeniesJti() {
        UUID userId = UUID.randomUUID();
        Duration ttl = Duration.ofMinutes(10);

        useCase.execute(new LogoutCommand(userId, "jti-1", ttl, true));

        verify(identityProviderPort).revokeSessions(userId, true);
        verify(tokenDenylistService).deny("jti-1", ttl);
    }
}
