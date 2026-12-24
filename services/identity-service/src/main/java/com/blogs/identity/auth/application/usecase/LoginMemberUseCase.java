package com.blogs.identity.auth.application.usecase;

import com.blogs.identity.shared.application.command.LoginCommand;
import com.blogs.identity.shared.application.command.TokenResponse;
import com.blogs.identity.shared.application.port.IdentityProviderPort;
import com.blogs.identity.shared.domain.exception.InvalidCredentialsException;
import com.blogs.identity.shared.domain.model.AccountStatus;
import com.blogs.identity.shared.domain.model.Email;
import com.blogs.identity.shared.domain.model.UserAccount;
import com.blogs.identity.shared.domain.repository.UserAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/** Use case đăng nhập dành cho Member (kiểm tra SUSPENDED và email đã xác thực). */
@Service
@RequiredArgsConstructor
public class LoginMemberUseCase {

    private final IdentityProviderPort identityProviderPort;
    private final UserAccountRepository userAccountRepository;

    public TokenResponse execute(LoginCommand command) {
        Email email = new Email(command.email());
        UserAccount user = userAccountRepository.findByEmail(email)
                .orElseThrow(InvalidCredentialsException::new);
        if (user.getStatus() == AccountStatus.SUSPENDED) {
            throw new IllegalStateException("Your account has been suspended");
        }
        if (!user.isEmailVerified()) {
            throw new IllegalStateException("Please verify your email address before signing in");
        }
        return identityProviderPort.login(email, command.password());
    }
}
