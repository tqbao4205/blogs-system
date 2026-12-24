package com.blogs.identity.password.application.usecase;

import com.blogs.common.redis.SafeCacheService;
import com.blogs.identity.shared.application.port.ActionTokenStorePort;
import com.blogs.identity.shared.application.port.DomainEventPublisherPort;
import com.blogs.identity.shared.application.port.IdentityProviderPort;
import com.blogs.identity.shared.domain.event.AdminActionAuditedEvent;
import com.blogs.identity.shared.domain.exception.UserNotFoundException;
import com.blogs.identity.shared.domain.model.AuditLog;
import com.blogs.identity.shared.domain.model.Role;
import com.blogs.identity.shared.domain.model.UserAccount;
import com.blogs.identity.shared.domain.repository.AuditLogRepository;
import com.blogs.identity.shared.domain.repository.UserAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/** Use case đặt lại mật khẩu bằng token 1 lần và thu hồi toàn bộ phiên đăng nhập cũ. */
@Service
@RequiredArgsConstructor
public class ResetPasswordUseCase {

    private static final String ADMIN_RESET_COMPLETED = "admin_password_reset_completed";

    private final UserAccountRepository userAccountRepository;
    private final AuditLogRepository auditLogRepository;
    private final ActionTokenStorePort actionTokenStorePort;
    private final IdentityProviderPort identityProviderPort;
    private final DomainEventPublisherPort eventPublisherPort;
    private final SafeCacheService safeCacheService;

    @Transactional
    public void execute(String rawToken, String newPassword, String ipAddress, String userAgent) {
        UUID userId = actionTokenStorePort.consumeToken(ForgotPasswordUseCase.TOKEN_PURPOSE, rawToken)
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
            auditLogRepository.save(AuditLog.create(
                    user.getId(), ADMIN_RESET_COMPLETED, ipAddress, userAgent,
                    Map.of("email", user.getEmail().value()), now
            ));
            eventPublisherPort.publish(new AdminActionAuditedEvent(
                    UUID.randomUUID(), user.getId(), ADMIN_RESET_COMPLETED, now
            ));
        }
    }
}
