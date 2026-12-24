package com.blogs.identity.integration;

import com.blogs.identity.shared.domain.model.AccountStatus;
import com.blogs.identity.shared.domain.model.AuditLog;
import com.blogs.identity.shared.domain.model.Email;
import com.blogs.identity.shared.domain.model.Role;
import com.blogs.identity.shared.domain.model.UserAccount;
import com.blogs.identity.shared.domain.repository.AuditLogRepository;
import com.blogs.identity.shared.domain.repository.UserAccountRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Integration Test kiểm chứng Flyway V1 + V2, Hibernate ddl-auto: validate,
 * ràng buộc unique, filter/pagination và cột JSONB trên PostgreSQL thật.
 */
class IdentityPersistenceIT extends AbstractIdentityIntegrationTest {

    @Autowired
    private UserAccountRepository userAccountRepository;

    @Autowired
    private AuditLogRepository auditLogRepository;

    @Test
    void saveFindFilterAndEnforceUniqueEmailOnPostgres() {
        Instant now = Instant.now();
        UserAccount alice = UserAccount.registerMember(UUID.randomUUID(), new Email("alice@blogs.local"), "Alice", now);
        UserAccount bob = UserAccount.registerMember(UUID.randomUUID(), new Email("bob@blogs.local"), "Bob", now);
        bob.suspend(now);
        UserAccount admin = new UserAccount(UUID.randomUUID(), new Email("admin@blogs.local"), "Admin",
                Role.ADMIN, AccountStatus.ACTIVE, true, now, "Bio", null, "admin-slug", Map.of(), null, now, now);

        userAccountRepository.save(alice);
        userAccountRepository.save(bob);
        userAccountRepository.save(admin);

        assertThat(userAccountRepository.findById(alice.getId())).isPresent();
        assertThat(userAccountRepository.findByEmail(new Email("alice@blogs.local"))).isPresent();
        assertThat(userAccountRepository.findBySlug("admin-slug")).isPresent();

        // Kiểm tra lọc theo status và emailContains không phân biệt hoa thường + phân trang
        List<UserAccount> activeMatches = userAccountRepository.findAll(AccountStatus.ACTIVE, "ALICE", 0, 10);
        assertThat(activeMatches).hasSize(1);
        assertThat(activeMatches.get(0).getEmail().value()).isEqualTo("alice@blogs.local");

        List<UserAccount> suspended = userAccountRepository.findAll(AccountStatus.SUSPENDED, null, 0, 10);
        assertThat(suspended).hasSize(1);
        assertThat(suspended.get(0).getEmail().value()).isEqualTo("bob@blogs.local");

        // Kiểm tra ràng buộc UNIQUE(email)
        UserAccount duplicate = UserAccount.registerMember(UUID.randomUUID(), new Email("alice@blogs.local"), "Alice 2", now);
        assertThatThrownBy(() -> userAccountRepository.save(duplicate))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void auditLogStoresJsonbMetadataAndReturnsMostRecentFirst() {
        Instant t1 = Instant.parse("2026-12-24T08:00:00Z");
        Instant t2 = Instant.parse("2026-12-24T09:00:00Z");
        UUID actorId = UUID.randomUUID();
        UserAccount admin = new UserAccount(actorId, new Email("admin-audit@blogs.local"), "Admin",
                Role.ADMIN, AccountStatus.ACTIVE, true, t1, null, null, null, Map.of(), null, t1, t1);
        userAccountRepository.save(admin);

        auditLogRepository.save(AuditLog.create(
                actorId, "admin_login_success", "127.0.0.1", "JUnit", Map.of("email", "admin@blogs.local"), t1));
        auditLogRepository.save(AuditLog.create(
                actorId, "admin_member_suspended", "127.0.0.1", "JUnit", Map.of("target", "bob@blogs.local"), t2));

        List<AuditLog> recent = auditLogRepository.findRecent(10);
        assertThat(recent).hasSize(2);
        assertThat(recent.get(0).action()).isEqualTo("admin_member_suspended");
        assertThat(recent.get(0).metadata()).containsEntry("target", "bob@blogs.local");
        assertThat(recent.get(1).action()).isEqualTo("admin_login_success");
    }
}
