package com.blogs.identity.application.usecase;

import com.blogs.common.redis.SafeCacheService;
import com.blogs.identity.application.port.DomainEventPublisherPort;
import com.blogs.identity.application.port.IdentityProviderPort;
import com.blogs.identity.application.query.AdminUserSummary;
import com.blogs.identity.domain.event.AdminActionAuditedEvent;
import com.blogs.identity.domain.model.AccountStatus;
import com.blogs.identity.domain.model.AuditLog;
import com.blogs.identity.domain.model.Email;
import com.blogs.identity.domain.model.Role;
import com.blogs.identity.domain.model.UserAccount;
import com.blogs.identity.domain.repository.AuditLogRepository;
import com.blogs.identity.domain.repository.UserAccountRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminUserUseCaseTest {

    @Mock private UserAccountRepository userAccountRepository;
    @Mock private AuditLogRepository auditLogRepository;
    @Mock private IdentityProviderPort identityProviderPort;
    @Mock private SafeCacheService safeCacheService;
    @Mock private DomainEventPublisherPort eventPublisherPort;

    @InjectMocks
    private AdminUserUseCase useCase;

    @Test
    void listsAndGetsUsers() {
        UUID id = UUID.randomUUID();
        UserAccount member = UserAccount.registerMember(id, new Email("m@b.com"), "Member", Instant.now());
        when(userAccountRepository.findAll(AccountStatus.ACTIVE, "m@", 0, 20)).thenReturn(List.of(member));
        when(userAccountRepository.findById(id)).thenReturn(Optional.of(member));

        assertThat(useCase.listUsers(AccountStatus.ACTIVE, "m@", 0, 20)).hasSize(1);
        assertThat(useCase.getUser(id).email()).isEqualTo("m@b.com");
    }

    @Test
    void suspendsMemberAndSyncsKeycloak() {
        UUID adminId = UUID.randomUUID();
        UUID memberId = UUID.randomUUID();
        UserAccount member = UserAccount.registerMember(memberId, new Email("m@b.com"), "Member", Instant.now());
        when(userAccountRepository.findById(memberId)).thenReturn(Optional.of(member));

        AdminUserSummary result = useCase.suspendUser(adminId, memberId, "127.0.0.1", "JUnit");

        assertThat(result.status()).isEqualTo("suspended");
        verify(identityProviderPort).setUserEnabled(memberId, false);
        verify(identityProviderPort).revokeSessions(memberId, true);
        verify(safeCacheService).evict("identity:profile:" + memberId);
        verify(auditLogRepository).save(any());
        verify(eventPublisherPort).publish(any(AdminActionAuditedEvent.class));
    }

    @Test
    void rejectsSuspendingSelfOrAnotherAdmin() {
        UUID adminId = UUID.randomUUID();
        UUID otherAdminId = UUID.randomUUID();
        Instant now = Instant.now();
        UserAccount otherAdmin = new UserAccount(otherAdminId, new Email("a2@b.com"), "Admin 2", Role.ADMIN,
                AccountStatus.ACTIVE, true, now, null, null, null, Map.of(), null, now, now);
        when(userAccountRepository.findById(otherAdminId)).thenReturn(Optional.of(otherAdmin));

        assertThatThrownBy(() -> useCase.suspendUser(adminId, adminId, "127.0.0.1", "JUnit"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> useCase.suspendUser(adminId, otherAdminId, "127.0.0.1", "JUnit"))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void activatesMemberAndReadsAuditLogs() {
        UUID adminId = UUID.randomUUID();
        UUID memberId = UUID.randomUUID();
        UserAccount member = UserAccount.registerMember(memberId, new Email("m@b.com"), "Member", Instant.now());
        member.suspend(Instant.now());
        AuditLog log = AuditLog.create(adminId, "admin_member_suspended", "127.0.0.1", "JUnit", Map.of(), Instant.now());

        when(userAccountRepository.findById(memberId)).thenReturn(Optional.of(member));
        when(auditLogRepository.findRecent(10)).thenReturn(List.of(log));

        assertThat(useCase.activateUser(adminId, memberId, "127.0.0.1", "JUnit").status()).isEqualTo("active");
        verify(identityProviderPort).setUserEnabled(memberId, true);
        assertThat(useCase.getRecentAuditLogs(10)).hasSize(1);
    }
}
