package com.blogs.identity.integration;

import com.blogs.identity.admin.application.usecase.SuspendUserUseCase;
import com.blogs.identity.profile.application.usecase.UpdateProfileUseCase;
import com.blogs.identity.shared.application.command.UpdateProfileCommand;
import com.blogs.identity.shared.domain.model.AccountStatus;
import com.blogs.identity.shared.domain.model.Email;
import com.blogs.identity.shared.domain.model.Role;
import com.blogs.identity.shared.domain.model.UserAccount;
import com.blogs.identity.shared.domain.repository.UserAccountRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.doThrow;

/**
 * Integration Test kiểm chứng Transactional Outbox Pattern trên PostgreSQL thật:
 * 1. Ghi dữ liệu chính + outbox_events trong cùng 1 transaction.
 * 2. Rollback toàn bộ (không để lại outbox_events mồ côi) khi có lỗi giữa chừng.
 */
class IdentityOutboxIT extends AbstractIdentityIntegrationTest {

    @Autowired
    private UserAccountRepository userAccountRepository;

    @Autowired
    private UpdateProfileUseCase updateProfileUseCase;

    @Autowired
    private SuspendUserUseCase suspendUserUseCase;

    @Test
    void updateProfileWritesUserAndOutboxEventAtomically() {
        UUID userId = UUID.randomUUID();
        UserAccount user = UserAccount.registerMember(userId, new Email("outbox@blogs.local"), "Before", Instant.now());
        userAccountRepository.save(user);

        updateProfileUseCase.execute(new UpdateProfileCommand(userId, "After", "Bio", null, null, 0, null));

        String savedName = jdbcTemplate.queryForObject(
                "SELECT display_name FROM users WHERE id = ?", String.class, userId);
        assertThat(savedName).isEqualTo("After");

        List<Map<String, Object>> events = jdbcTemplate.queryForList(
                "SELECT aggregate_type, event_type, status, payload::text AS payload FROM outbox_events WHERE aggregate_id = ?",
                userId);
        assertThat(events).hasSize(1);
        assertThat(events.get(0).get("aggregate_type")).isEqualTo("USER");
        assertThat(events.get(0).get("event_type")).isEqualTo("PROFILE_UPDATED");
        assertThat(events.get(0).get("status")).isEqualTo("PENDING");
        assertThat((String) events.get(0).get("payload")).contains("\"displayName\": \"After\"");
    }

    @Test
    void suspendUserPersistsStatusAuditLogAndOutboxEvents() {
        Instant now = Instant.now();
        UUID adminId = UUID.randomUUID();
        UUID memberId = UUID.randomUUID();
        UserAccount admin = new UserAccount(adminId, new Email("admin@blogs.local"), "Admin",
                Role.ADMIN, AccountStatus.ACTIVE, true, now, null, null, null, Map.of(), null, now, now);
        UserAccount member = UserAccount.registerMember(memberId, new Email("m@blogs.local"), "Member", now);
        userAccountRepository.save(admin);
        userAccountRepository.save(member);

        suspendUserUseCase.execute(adminId, memberId, "127.0.0.1", "JUnit");

        String status = jdbcTemplate.queryForObject("SELECT status FROM users WHERE id = ?", String.class, memberId);
        assertThat(status).isEqualTo("suspended");

        Integer auditCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM audit_logs", Integer.class);
        assertThat(auditCount).isEqualTo(1);

        List<String> eventTypes = jdbcTemplate.queryForList(
                "SELECT event_type FROM outbox_events ORDER BY event_type", String.class);
        assertThat(eventTypes).containsExactly("ADMIN_ACTION_AUDITED", "MEMBER_SUSPENDED");
    }

    @Test
    void suspendUserRollsBackWhenIdentityProviderFails() {
        UUID adminId = UUID.randomUUID();
        UUID memberId = UUID.randomUUID();
        UserAccount member = UserAccount.registerMember(memberId, new Email("rb@blogs.local"), "Rollback", Instant.now());
        userAccountRepository.save(member);

        doThrow(new RuntimeException("Keycloak down")).when(identityProviderPort).setUserEnabled(memberId, false);

        assertThatThrownBy(() -> suspendUserUseCase.execute(adminId, memberId, "127.0.0.1", "JUnit"))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Keycloak down");

        String status = jdbcTemplate.queryForObject("SELECT status FROM users WHERE id = ?", String.class, memberId);
        assertThat(status).isEqualTo("active");
        assertThat(jdbcTemplate.queryForObject("SELECT COUNT(*) FROM audit_logs", Integer.class)).isZero();
        assertThat(jdbcTemplate.queryForObject("SELECT COUNT(*) FROM outbox_events", Integer.class)).isZero();
    }
}
