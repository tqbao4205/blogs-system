package com.blogs.identity.application.usecase;

import com.blogs.identity.application.command.LoginCommand;
import com.blogs.identity.application.command.TokenResponse;
import com.blogs.identity.application.port.IdentityProviderPort;
import com.blogs.identity.domain.model.Email;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthFacadeUseCase {

    private final IdentityProviderPort identityProviderPort;

    public TokenResponse loginMember(LoginCommand command) {
        Email email = new Email(command.email());
        return identityProviderPort.login(email, command.password());
    }
}
