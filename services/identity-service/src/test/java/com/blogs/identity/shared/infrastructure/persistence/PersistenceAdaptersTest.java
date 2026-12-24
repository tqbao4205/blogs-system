package com.blogs.identity.shared.infrastructure.persistence;

import com.blogs.identity.shared.domain.model.AuditLog;
import com.blogs.identity.shared.domain.model.Email;
import com.blogs.identity.shared.domain.model.UserAccount;
import com.blogs.identity.shared.infrastructure.persistence.entity.AuditLogJpaEntity;
import com.blogs.identity.shared.infrastructure.persistence.entity.UserAccountJpaEntity;
import com.blogs.identity.shared.infrastructure.persistence.mapper.UserAccountPersistenceMapper;
import com.blogs.identity.shared.infrastructure.persistence.repository.SpringDataAuditLogRepository;
import com.blogs.identity.shared.infrastructure.persistence.repository.SpringDataUserAccountRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PersistenceAdaptersTest {

    @Mock
    private SpringDataUserAccountRepository userRepo;
    @Mock
    private SpringDataAuditLogRepository auditRepo;
    @Mock
    private UserAccountPersistenceMapper mapper;

    @Test
    void savesAndFindsUserAccount() {
        UserAccountRepositoryAdapter adapter = new UserAccountRepositoryAdapter(userRepo, mapper);
        UUID id = UUID.randomUUID();
        UserAccount user = UserAccount.registerMember(id, new Email("a@b.com"), "Alice", Instant.now());
        UserAccountJpaEntity entity = new UserAccountJpaEntity();

        when(mapper.toEntity(user)).thenReturn(entity);
        when(userRepo.save(entity)).thenReturn(entity);
        when(mapper.toDomain(entity)).thenReturn(user);
        when(userRepo.findById(id)).thenReturn(Optional.of(entity));
        when(userRepo.findByEmail("a@b.com")).thenReturn(Optional.of(entity));
        when(userRepo.existsByEmail("a@b.com")).thenReturn(true);

        assertThat(adapter.save(user)).isEqualTo(user);
        assertThat(adapter.findById(id)).contains(user);
        assertThat(adapter.findByEmail(new Email("a@b.com"))).contains(user);
        assertThat(adapter.existsByEmail(new Email("a@b.com"))).isTrue();
    }

    @Test
    void savesAuditLog() {
        AuditLogRepositoryAdapter adapter = new AuditLogRepositoryAdapter(auditRepo, mapper);
        AuditLog log = AuditLog.create(UUID.randomUUID(), "admin_password_changed", "127.0.0.1", "JUnit", Map.of(), Instant.now());
        AuditLogJpaEntity entity = new AuditLogJpaEntity();

        when(mapper.toEntity(log)).thenReturn(entity);
        when(auditRepo.save(entity)).thenReturn(entity);
        when(mapper.toDomain(entity)).thenReturn(log);

        assertThat(adapter.save(log)).isEqualTo(log);
    }
}
