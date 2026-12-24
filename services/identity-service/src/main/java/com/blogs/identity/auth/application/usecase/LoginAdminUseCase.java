package com.blogs.identity.auth.application.usecase;

import com.blogs.identity.shared.application.command.LoginCommand;
import com.blogs.identity.shared.application.command.TokenResponse;
import com.blogs.identity.shared.application.port.IdentityProviderPort;
import com.blogs.identity.shared.domain.exception.InvalidCredentialsException;
import com.blogs.identity.shared.domain.model.AuditLog;
import com.blogs.identity.shared.domain.model.Email;
import com.blogs.identity.shared.domain.model.Role;
import com.blogs.identity.shared.domain.model.UserAccount;
import com.blogs.identity.shared.domain.repository.AuditLogRepository;
import com.blogs.identity.shared.domain.repository.UserAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/** Use case đăng nhập dành cho Admin (bắt buộc role ADMIN và ghi audit log). */
@Service
@RequiredArgsConstructor
public class LoginAdminUseCase {

    private static final String ADMIN_LOGIN_SUCCESS = "admin_login_success";
    private static final String ADMIN_LOGIN_FAILED = "admin_login_failed";

    private final IdentityProviderPort identityProviderPort;
    private final UserAccountRepository userAccountRepository;
    private final AuditLogRepository auditLogRepository;

    public TokenResponse execute(LoginCommand command) {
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

    private void recordAudit(UUID actorId, String action, String email, LoginCommand command) {
        auditLogRepository.save(AuditLog.create(
                actorId, action, command.ipAddress(), command.userAgent(),
                Map.of("email", email), Instant.now()
        ));
    }
}
