package com.blogs.identity.auth.application.usecase;

import com.blogs.common.redis.TokenDenylistService;
import com.blogs.identity.shared.application.command.LogoutCommand;
import com.blogs.identity.shared.application.port.IdentityProviderPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LogoutUseCase {

    private final IdentityProviderPort identityProviderPort;
    private final TokenDenylistService tokenDenylistService;

    public void execute(LogoutCommand command) {
        identityProviderPort.revokeSessions(command.userId(), command.allDevices());
        tokenDenylistService.deny(command.accessTokenJti(), command.remainingTokenTtl());
    }
}
