package com.blogs.identity.application.usecase;

import com.blogs.identity.application.command.LoginCommand;
import com.blogs.identity.application.command.TokenResponse;
import com.blogs.identity.application.port.IdentityProviderPort;
import com.blogs.identity.domain.exception.InvalidCredentialsException;
import com.blogs.identity.domain.model.AccountStatus;
import com.blogs.identity.domain.model.AuditLog;
import com.blogs.identity.domain.model.Email;
import com.blogs.identity.domain.model.Role;
import com.blogs.identity.domain.model.UserAccount;
import com.blogs.identity.domain.repository.AuditLogRepository;
import com.blogs.identity.domain.repository.UserAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthFacadeUseCase {

    private static final String ADMIN_LOGIN_SUCCESS = "admin_login_success";
    private static final String ADMIN_LOGIN_FAILED = "admin_login_failed";
    private static final Set<String> ALLOWED_OAUTH_PROVIDERS = Set.of("google", "github");

    private final IdentityProviderPort identityProviderPort;
    private final UserAccountRepository userAccountRepository;
    private final AuditLogRepository auditLogRepository;

    public TokenResponse loginMember(LoginCommand command) {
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

    public TokenResponse loginAdmin(LoginCommand command) {
        Email email = new Email(command.email());
        Optional<UserAccount> userOpt = userAccountRepository.findByEmail(email);

        if (userOpt.isEmpty() || userOpt.get().getRole() != Role.ADMIN) {
            recordAudit(null, ADMIN_LOGIN_FAILED, email.value(), command);
            throw new InvalidCredentialsException();
        }

        UserAccount admin = userOpt.get();
        try {
            TokenResponse tokens = identityProviderPort.login(email, command.password());
            recordAudit(admin.getId(), ADMIN_LOGIN_SUCCESS, email.value(), command);
            return tokens;
        } catch (InvalidCredentialsException ex) {
            recordAudit(admin.getId(), ADMIN_LOGIN_FAILED, email.value(), command);
            throw ex;
        }
    }

    public TokenResponse refresh(String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) {
            throw new InvalidCredentialsException();
        }
        return identityProviderPort.refreshToken(refreshToken);
    }

    public String getOAuthUrl(String provider, String redirectUri) {
        String normalized = provider == null ? "" : provider.trim().toLowerCase();
        if (!ALLOWED_OAUTH_PROVIDERS.contains(normalized)) {
            throw new IllegalArgumentException("Unsupported OAuth provider: " + provider);
        }
        return identityProviderPort.buildOAuthAuthorizeUrl(normalized, redirectUri);
    }

    private void recordAudit(UUID actorId, String action, String email, LoginCommand command) {
        auditLogRepository.save(AuditLog.create(
                actorId,
                action,
                command.ipAddress(),
                command.userAgent(),
                Map.of("email", email),
                Instant.now()
        ));
    }
}
