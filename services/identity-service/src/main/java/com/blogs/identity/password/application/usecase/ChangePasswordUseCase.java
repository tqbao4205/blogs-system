package com.blogs.identity.password.application.usecase;

import com.blogs.identity.shared.application.command.ChangePasswordCommand;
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

@Service
@RequiredArgsConstructor
public class ChangePasswordUseCase {

    private static final String ADMIN_PASSWORD_CHANGED = "admin_password_changed";

    private final UserAccountRepository userAccountRepository;
    private final AuditLogRepository auditLogRepository;
    private final IdentityProviderPort identityProviderPort;
    private final DomainEventPublisherPort eventPublisherPort;

    @Transactional
    public void execute(ChangePasswordCommand command) {
        UserAccount user = userAccountRepository.findById(command.userId())
                .orElseThrow(() -> new UserNotFoundException(command.userId().toString()));

        identityProviderPort.changePassword(user.getId(), command.newPassword());

        if (user.getRole() == Role.ADMIN) {
            Instant now = Instant.now();
            auditLogRepository.save(AuditLog.create(
                    user.getId(),
                    ADMIN_PASSWORD_CHANGED,
                    command.ipAddress(),
                    command.userAgent(),
                    Map.of("email", user.getEmail().value()),
                    now
            ));
            eventPublisherPort.publish(new AdminActionAuditedEvent(
                    UUID.randomUUID(),
                    user.getId(),
                    ADMIN_PASSWORD_CHANGED,
                    now
            ));
        }
    }
}
