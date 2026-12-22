package com.blogs.identity.application.usecase;

import com.blogs.common.redis.SafeCacheService;
import com.blogs.identity.application.port.DomainEventPublisherPort;
import com.blogs.identity.application.port.IdentityProviderPort;
import com.blogs.identity.application.query.AdminUserSummary;
import com.blogs.identity.domain.event.AdminActionAuditedEvent;
import com.blogs.identity.domain.event.MemberSuspendedEvent;
import com.blogs.identity.domain.exception.UserNotFoundException;
import com.blogs.identity.domain.model.AccountStatus;
import com.blogs.identity.domain.model.AuditLog;
import com.blogs.identity.domain.model.Role;
import com.blogs.identity.domain.model.UserAccount;
import com.blogs.identity.domain.repository.AuditLogRepository;
import com.blogs.identity.domain.repository.UserAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AdminUserUseCase {

    private static final String ACTION_SUSPEND = "admin_member_suspended";
    private static final String ACTION_ACTIVATE = "admin_member_activated";

    private final UserAccountRepository userAccountRepository;
    private final AuditLogRepository auditLogRepository;
    private final IdentityProviderPort identityProviderPort;
    private final SafeCacheService safeCacheService;
    private final DomainEventPublisherPort eventPublisherPort;

    @Transactional(readOnly = true)
    public List<AdminUserSummary> listUsers(AccountStatus status, String emailContains, int page, int size) {
        return userAccountRepository.findAll(status, emailContains, Math.max(page, 0), Math.min(Math.max(size, 1), 100))
                .stream()
                .map(this::toSummary)
                .toList();
    }

    @Transactional(readOnly = true)
    public AdminUserSummary getUser(UUID userId) {
        return userAccountRepository.findById(userId)
                .map(this::toSummary)
                .orElseThrow(() -> new UserNotFoundException(userId.toString()));
    }

    @Transactional
    public AdminUserSummary suspendUser(UUID actorId, UUID targetUserId, String ipAddress, String userAgent) {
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

        recordAuditAndEvent(actorId, target, ACTION_SUSPEND, ipAddress, userAgent, now);
        eventPublisherPort.publish(new MemberSuspendedEvent(
                UUID.randomUUID(),
                target.getId(),
                target.getEmail().value(),
                target.getDisplayName(),
                now
        ));
        return toSummary(target);
    }

    @Transactional
    public AdminUserSummary activateUser(UUID actorId, UUID targetUserId, String ipAddress, String userAgent) {
        UserAccount target = userAccountRepository.findById(targetUserId)
                .orElseThrow(() -> new UserNotFoundException(targetUserId.toString()));

        Instant now = Instant.now();
        target.activate(now);
        userAccountRepository.save(target);
        identityProviderPort.setUserEnabled(target.getId(), true);
        safeCacheService.evict("identity:profile:" + target.getId());

        recordAuditAndEvent(actorId, target, ACTION_ACTIVATE, ipAddress, userAgent, now);
        return toSummary(target);
    }

    @Transactional(readOnly = true)
    public List<AuditLog> getRecentAuditLogs(int limit) {
        return auditLogRepository.findRecent(limit);
    }

    private void recordAuditAndEvent(
            UUID actorId, UserAccount target, String action, String ipAddress, String userAgent, Instant now
    ) {
        auditLogRepository.save(AuditLog.create(
                actorId,
                action,
                ipAddress,
                userAgent,
                Map.of("targetUserId", target.getId().toString(), "email", target.getEmail().value()),
                now
        ));
        eventPublisherPort.publish(new AdminActionAuditedEvent(UUID.randomUUID(), actorId, action, now));
    }

    private AdminUserSummary toSummary(UserAccount user) {
        return new AdminUserSummary(
                user.getId(),
                user.getEmail().value(),
                user.getDisplayName(),
                user.getRole().toKeycloakRole(),
                user.getStatus().toDbValue(),
                user.isEmailVerified(),
                user.getLastLoginAt(),
                user.getCreatedAt()
        );
    }
}
