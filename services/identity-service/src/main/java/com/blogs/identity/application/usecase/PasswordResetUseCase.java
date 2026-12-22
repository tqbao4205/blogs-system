package com.blogs.identity.application.usecase;

import com.blogs.common.redis.SafeCacheService;
import com.blogs.identity.application.port.ActionTokenStorePort;
import com.blogs.identity.application.port.DomainEventPublisherPort;
import com.blogs.identity.application.port.IdentityProviderPort;
import com.blogs.identity.domain.event.AdminActionAuditedEvent;
import com.blogs.identity.domain.event.PasswordResetRequestedEvent;
import com.blogs.identity.domain.exception.UserNotFoundException;
import com.blogs.identity.domain.model.AccountStatus;
import com.blogs.identity.domain.model.AuditLog;
import com.blogs.identity.domain.model.Email;
import com.blogs.identity.domain.model.Role;
import com.blogs.identity.domain.model.UserAccount;
import com.blogs.identity.domain.repository.AuditLogRepository;
import com.blogs.identity.domain.repository.UserAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PasswordResetUseCase {

    static final String TOKEN_PURPOSE = "reset";
    private static final Duration RESET_TOKEN_TTL = Duration.ofMinutes(30);
    private static final String ADMIN_RESET_REQUESTED = "admin_password_reset_requested";
    private static final String ADMIN_RESET_COMPLETED = "admin_password_reset_completed";

    private final UserAccountRepository userAccountRepository;
    private final AuditLogRepository auditLogRepository;
    private final ActionTokenStorePort actionTokenStorePort;
    private final IdentityProviderPort identityProviderPort;
    private final DomainEventPublisherPort eventPublisherPort;
    private final SafeCacheService safeCacheService;

    @Transactional
    public void requestPasswordReset(String rawEmail, String ipAddress, String userAgent) {
        Email email = new Email(rawEmail);
        userAccountRepository.findByEmail(email)
                .filter(user -> user.getStatus() == AccountStatus.ACTIVE)
                .ifPresent(user -> {
                    String token = actionTokenStorePort.issueToken(TOKEN_PURPOSE, user.getId(), RESET_TOKEN_TTL);
                    boolean isAdmin = user.getRole() == Role.ADMIN;
                    Instant now = Instant.now();

                    eventPublisherPort.publish(new PasswordResetRequestedEvent(
                            UUID.randomUUID(),
                            user.getId(),
                            user.getEmail().value(),
                            user.getDisplayName(),
                            token,
                            isAdmin,
                            now
                    ));

                    if (isAdmin) {
                        recordAdminAudit(user, ADMIN_RESET_REQUESTED, ipAddress, userAgent, now);
                    }
                });
    }

    @Transactional
    public void resetPassword(String rawToken, String newPassword, String ipAddress, String userAgent) {
        UUID userId = actionTokenStorePort.consumeToken(TOKEN_PURPOSE, rawToken)
                .orElseThrow(() -> new IllegalArgumentException("Invalid or expired password reset token"));

        UserAccount user = userAccountRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId.toString()));

        identityProviderPort.changePassword(user.getId(), newPassword);
        identityProviderPort.revokeSessions(user.getId(), true);

        Instant now = Instant.now();
        if (!user.isEmailVerified()) {
            user.markEmailVerified(now);
            userAccountRepository.save(user);
            safeCacheService.evict("identity:profile:" + user.getId());
        }

        if (user.getRole() == Role.ADMIN) {
            recordAdminAudit(user, ADMIN_RESET_COMPLETED, ipAddress, userAgent, now);
            eventPublisherPort.publish(new AdminActionAuditedEvent(
                    UUID.randomUUID(), user.getId(), ADMIN_RESET_COMPLETED, now
            ));
        }
    }

    private void recordAdminAudit(UserAccount admin, String action, String ipAddress, String userAgent, Instant now) {
        auditLogRepository.save(AuditLog.create(
                admin.getId(),
                action,
                ipAddress,
                userAgent,
                Map.of("email", admin.getEmail().value()),
                now
        ));
    }
}
