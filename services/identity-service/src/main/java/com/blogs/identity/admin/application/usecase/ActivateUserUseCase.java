package com.blogs.identity.admin.application.usecase;

import com.blogs.common.redis.SafeCacheService;
import com.blogs.identity.shared.application.port.DomainEventPublisherPort;
import com.blogs.identity.shared.application.port.IdentityProviderPort;
import com.blogs.identity.shared.application.query.AdminUserSummary;
import com.blogs.identity.shared.domain.event.AdminActionAuditedEvent;
import com.blogs.identity.shared.domain.exception.UserNotFoundException;
import com.blogs.identity.shared.domain.model.AuditLog;
import com.blogs.identity.shared.domain.model.UserAccount;
import com.blogs.identity.shared.domain.repository.AuditLogRepository;
import com.blogs.identity.shared.domain.repository.UserAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/** Use case Admin mở khóa lại tài khoản Member đã bị suspend. */
@Service
@RequiredArgsConstructor
public class ActivateUserUseCase {

    private static final String ACTION_ACTIVATE = "admin_member_activated";

    private final UserAccountRepository userAccountRepository;
    private final AuditLogRepository auditLogRepository;
    private final IdentityProviderPort identityProviderPort;
    private final SafeCacheService safeCacheService;
    private final DomainEventPublisherPort eventPublisherPort;

    @Transactional
    public AdminUserSummary execute(UUID actorId, UUID targetUserId, String ipAddress, String userAgent) {
        UserAccount target = userAccountRepository.findById(targetUserId)
                .orElseThrow(() -> new UserNotFoundException(targetUserId.toString()));

        Instant now = Instant.now();
        target.activate(now);
        userAccountRepository.save(target);
        identityProviderPort.setUserEnabled(target.getId(), true);
        safeCacheService.evict("identity:profile:" + target.getId());

        auditLogRepository.save(AuditLog.create(
                actorId, ACTION_ACTIVATE, ipAddress, userAgent,
                Map.of("targetUserId", target.getId().toString(), "email", target.getEmail().value()), now
        ));
        eventPublisherPort.publish(new AdminActionAuditedEvent(UUID.randomUUID(), actorId, ACTION_ACTIVATE, now));
        return ListAdminUsersUseCase.toSummary(target);
    }
}
