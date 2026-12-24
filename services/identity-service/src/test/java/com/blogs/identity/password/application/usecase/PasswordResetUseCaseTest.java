package com.blogs.identity.password.application.usecase;

import com.blogs.common.redis.SafeCacheService;
import com.blogs.identity.shared.application.port.ActionTokenStorePort;
import com.blogs.identity.shared.application.port.DomainEventPublisherPort;
import com.blogs.identity.shared.application.port.IdentityProviderPort;
import com.blogs.identity.shared.domain.event.AdminActionAuditedEvent;
import com.blogs.identity.shared.domain.event.PasswordResetRequestedEvent;
import com.blogs.identity.shared.domain.model.AccountStatus;
import com.blogs.identity.shared.domain.model.Email;
import com.blogs.identity.shared.domain.model.Role;
import com.blogs.identity.shared.domain.model.UserAccount;
import com.blogs.identity.shared.domain.repository.AuditLogRepository;
import com.blogs.identity.shared.domain.repository.UserAccountRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PasswordResetUseCaseTest {

    @Mock private UserAccountRepository userAccountRepository;
    @Mock private AuditLogRepository auditLogRepository;
    @Mock private ActionTokenStorePort actionTokenStorePort;
    @Mock private IdentityProviderPort identityProviderPort;
    @Mock private DomainEventPublisherPort eventPublisherPort;
    @Mock private SafeCacheService safeCacheService;

    @Test
    void silentlyIgnoresUnknownEmailOnForgotPassword() {
        ForgotPasswordUseCase useCase = new ForgotPasswordUseCase(
                userAccountRepository, auditLogRepository, actionTokenStorePort, eventPublisherPort);
        when(userAccountRepository.findByEmail(new Email("ghost@b.com"))).thenReturn(Optional.empty());

        useCase.execute("ghost@b.com", "127.0.0.1", "JUnit");

        verifyNoInteractions(actionTokenStorePort, eventPublisherPort, auditLogRepository);
    }

    @Test
    void issuesResetTokenAndAuditsForAdmin() {
        ForgotPasswordUseCase useCase = new ForgotPasswordUseCase(
                userAccountRepository, auditLogRepository, actionTokenStorePort, eventPublisherPort);
        UUID id = UUID.randomUUID();
        Instant now = Instant.now();
        UserAccount admin = new UserAccount(id, new Email("admin@blogs.local"), "Admin", Role.ADMIN,
                AccountStatus.ACTIVE, true, now, null, null, null, Map.of(), null, now, now);
        when(userAccountRepository.findByEmail(new Email("admin@blogs.local"))).thenReturn(Optional.of(admin));
        when(actionTokenStorePort.issueToken(eq("reset"), eq(id), eq(Duration.ofMinutes(30)))).thenReturn("rst-1");

        useCase.execute("admin@blogs.local", "127.0.0.1", "JUnit");

        verify(eventPublisherPort).publish(any(PasswordResetRequestedEvent.class));
        verify(auditLogRepository).save(any());
    }

    @Test
    void resetsPasswordRevokesSessionsAndMarksVerified() {
        ResetPasswordUseCase useCase = new ResetPasswordUseCase(
                userAccountRepository, auditLogRepository, actionTokenStorePort,
                identityProviderPort, eventPublisherPort, safeCacheService);
        UUID id = UUID.randomUUID();
        Instant now = Instant.now();
        UserAccount admin = new UserAccount(id, new Email("admin@blogs.local"), "Admin", Role.ADMIN,
                AccountStatus.ACTIVE, false, null, null, null, null, Map.of(), null, now, now);
        when(actionTokenStorePort.consumeToken("reset", "rst-1")).thenReturn(Optional.of(id));
        when(userAccountRepository.findById(id)).thenReturn(Optional.of(admin));

        useCase.execute("rst-1", "NewPass123", "127.0.0.1", "JUnit");

        verify(identityProviderPort).changePassword(id, "NewPass123");
        verify(identityProviderPort).revokeSessions(id, true);
        assertThat(admin.isEmailVerified()).isTrue();
        verify(auditLogRepository).save(any());
        verify(eventPublisherPort).publish(any(AdminActionAuditedEvent.class));
    }

    @Test
    void rejectsInvalidResetToken() {
        ResetPasswordUseCase useCase = new ResetPasswordUseCase(
                userAccountRepository, auditLogRepository, actionTokenStorePort,
                identityProviderPort, eventPublisherPort, safeCacheService);
        when(actionTokenStorePort.consumeToken("reset", "bad")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> useCase.execute("bad", "NewPass123", "127.0.0.1", "JUnit"))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
