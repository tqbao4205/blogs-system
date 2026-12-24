package com.blogs.identity.password.application.usecase;

import com.blogs.identity.shared.application.port.ActionTokenStorePort;
import com.blogs.identity.shared.application.port.DomainEventPublisherPort;
import com.blogs.identity.shared.domain.event.PasswordResetRequestedEvent;
import com.blogs.identity.shared.domain.model.AccountStatus;
import com.blogs.identity.shared.domain.model.AuditLog;
import com.blogs.identity.shared.domain.model.Email;
import com.blogs.identity.shared.domain.model.Role;
import com.blogs.identity.shared.domain.repository.AuditLogRepository;
import com.blogs.identity.shared.domain.repository.UserAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/** Use case yêu cầu đặt lại mật khẩu (gửi token TTL 30 phút qua email). */
@Service
@RequiredArgsConstructor
public class ForgotPasswordUseCase {

    static final String TOKEN_PURPOSE = "reset";
    private static final Duration RESET_TOKEN_TTL = Duration.ofMinutes(30);
    private static final String ADMIN_RESET_REQUESTED = "admin_password_reset_requested";

    private final UserAccountRepository userAccountRepository;
    private final AuditLogRepository auditLogRepository;
    private final ActionTokenStorePort actionTokenStorePort;
    private final DomainEventPublisherPort eventPublisherPort;

    @Transactional
    public void execute(String rawEmail, String ipAddress, String userAgent) {
        Email email = new Email(rawEmail);
        userAccountRepository.findByEmail(email)
                .filter(user -> user.getStatus() == AccountStatus.ACTIVE)
                .ifPresent(user -> {
                    String token = actionTokenStorePort.issueToken(TOKEN_PURPOSE, user.getId(), RESET_TOKEN_TTL);
                    boolean isAdmin = user.getRole() == Role.ADMIN;
                    Instant now = Instant.now();

                    eventPublisherPort.publish(new PasswordResetRequestedEvent(
                            UUID.randomUUID(), user.getId(), user.getEmail().value(),
                            user.getDisplayName(), token, isAdmin, now
                    ));

                    if (isAdmin) {
                        auditLogRepository.save(AuditLog.create(
                                user.getId(), ADMIN_RESET_REQUESTED, ipAddress, userAgent,
                                Map.of("email", user.getEmail().value()), now
                        ));
                    }
                });
    }
}
