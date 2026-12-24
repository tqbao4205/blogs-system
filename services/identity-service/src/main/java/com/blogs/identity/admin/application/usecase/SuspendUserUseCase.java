package com.blogs.identity.admin.application.usecase;

import com.blogs.common.redis.SafeCacheService;
import com.blogs.identity.shared.application.port.DomainEventPublisherPort;
import com.blogs.identity.shared.application.port.IdentityProviderPort;
import com.blogs.identity.shared.application.query.AdminUserSummary;
import com.blogs.identity.shared.domain.event.AdminActionAuditedEvent;
import com.blogs.identity.shared.domain.event.MemberSuspendedEvent;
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

/** Use case Admin khóa tài khoản Member, thu hồi phiên và gửi thông báo email. */
@Service
@RequiredArgsConstructor
public class SuspendUserUseCase {

    private static final String ACTION_SUSPEND = "admin_member_suspended";

    private final UserAccountRepository userAccountRepository;
    private final AuditLogRepository auditLogRepository;
    private final IdentityProviderPort identityProviderPort;
    private final SafeCacheService safeCacheService;
    private final DomainEventPublisherPort eventPublisherPort;

    @Transactional
    public AdminUserSummary execute(UUID actorId, UUID targetUserId, String ipAddress, String userAgent) {
        if (actorId.equals(targetUserId)) {
            throw new IllegalArgumentException("Admin cannot suspend their own account");
        }
        UserAccount target = userAccountRepository.findById(targetUserId)
                .orElseThrow(() -> new UserNotFoundException(targetUserId.toString()));
        if (target.getRole() == Role.ADMIN) {
            throw new IllegalStateException("Cannot suspend an admin account");
        }

        Instant now = Instant.now();
        target.suspend(now);
        userAccountRepository.save(target);
        identityProviderPort.setUserEnabled(target.getId(), false);
        identityProviderPort.revokeSessions(target.getId(), true);
        safeCacheService.evict("identity:profile:" + target.getId());

        auditLogRepository.save(AuditLog.create(
                actorId, ACTION_SUSPEND, ipAddress, userAgent,
                Map.of("targetUserId", target.getId().toString(), "email", target.getEmail().value()), now
        ));
        eventPublisherPort.publish(new AdminActionAuditedEvent(UUID.randomUUID(), actorId, ACTION_SUSPEND, now));
        eventPublisherPort.publish(new MemberSuspendedEvent(
                UUID.randomUUID(), target.getId(), target.getEmail().value(), target.getDisplayName(), now
        ));
        return ListAdminUsersUseCase.toSummary(target);
    }
}
