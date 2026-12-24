package com.blogs.identity.password.application.usecase;

import com.blogs.identity.shared.application.command.ChangePasswordCommand;
import com.blogs.identity.shared.application.port.DomainEventPublisherPort;
import com.blogs.identity.shared.application.port.IdentityProviderPort;
import com.blogs.identity.shared.domain.event.AdminActionAuditedEvent;
import com.blogs.identity.shared.domain.model.AccountStatus;
import com.blogs.identity.shared.domain.model.Email;
import com.blogs.identity.shared.domain.model.Role;
import com.blogs.identity.shared.domain.model.UserAccount;
import com.blogs.identity.shared.domain.repository.AuditLogRepository;
import com.blogs.identity.shared.domain.repository.UserAccountRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ChangePasswordUseCaseTest {

    @Mock
    private UserAccountRepository userAccountRepository;
    @Mock
    private AuditLogRepository auditLogRepository;
    @Mock
    private IdentityProviderPort identityProviderPort;
    @Mock
    private DomainEventPublisherPort eventPublisherPort;

    @InjectMocks
    private ChangePasswordUseCase useCase;

    @Test
    void changesMemberPasswordWithoutAuditLog() {
        UUID id = UUID.randomUUID();
        UserAccount member = UserAccount.registerMember(id, new Email("m@example.com"), "Member", Instant.now());
        when(userAccountRepository.findById(id)).thenReturn(Optional.of(member));

        useCase.execute(new ChangePasswordCommand(id, "NewPass123", "127.0.0.1", "JUnit"));

        verify(identityProviderPort).changePassword(id, "NewPass123");
        verify(auditLogRepository, never()).save(any());
        verify(eventPublisherPort, never()).publish(any());
    }

    @Test
    void changesAdminPasswordWithAuditLogAndEvent() {
        UUID id = UUID.randomUUID();
        Instant now = Instant.now();
        UserAccount admin = new UserAccount(id, new Email("a@example.com"), "Admin", Role.ADMIN,
                AccountStatus.ACTIVE, true, now, null, null, null, Map.of(), null, now, now);
        when(userAccountRepository.findById(id)).thenReturn(Optional.of(admin));

        useCase.execute(new ChangePasswordCommand(id, "NewPass123", "127.0.0.1", "JUnit"));

        verify(identityProviderPort).changePassword(id, "NewPass123");
        verify(auditLogRepository).save(any());
        verify(eventPublisherPort).publish(any(AdminActionAuditedEvent.class));
    }
}
