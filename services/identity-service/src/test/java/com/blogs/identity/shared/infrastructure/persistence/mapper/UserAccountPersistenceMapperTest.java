package com.blogs.identity.shared.infrastructure.persistence.mapper;

import com.blogs.identity.shared.domain.model.AccountStatus;
import com.blogs.identity.shared.domain.model.AuditLog;
import com.blogs.identity.shared.domain.model.Email;
import com.blogs.identity.shared.domain.model.Role;
import com.blogs.identity.shared.domain.model.UserAccount;
import com.blogs.identity.shared.infrastructure.persistence.entity.AuditLogJpaEntity;
import com.blogs.identity.shared.infrastructure.persistence.entity.UserAccountJpaEntity;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class UserAccountPersistenceMapperTest {

    private final UserAccountPersistenceMapper mapper = Mappers.getMapper(UserAccountPersistenceMapper.class);

    @Test
    void mapsUserAccountRoundTrip() {
        UUID id = UUID.randomUUID();
        Instant now = Instant.now();
        UserAccount domain = new UserAccount(
                id, new Email("alice@example.com"), "Alice", Role.ADMIN,
                AccountStatus.ACTIVE, true, now, "Bio", "http://img/a.png", "alice",
                Map.of("github", "https://github.com/alice"), now, now, now
        );

        UserAccountJpaEntity entity = mapper.toEntity(domain);
        assertThat(entity.getEmail()).isEqualTo("alice@example.com");
        assertThat(entity.getRole()).isEqualTo("admin");
        assertThat(entity.getStatus()).isEqualTo("active");

        UserAccount back = mapper.toDomain(entity);
        assertThat(back.getId()).isEqualTo(id);
        assertThat(back.getEmail().value()).isEqualTo("alice@example.com");
        assertThat(back.getRole()).isEqualTo(Role.ADMIN);
        assertThat(back.getStatus()).isEqualTo(AccountStatus.ACTIVE);
        assertThat(back.getSocialLinks()).containsEntry("github", "https://github.com/alice");
    }

    @Test
    void mapsAuditLogRoundTrip() {
        AuditLog log = AuditLog.create(
                UUID.randomUUID(), "admin_password_changed", "127.0.0.1", "JUnit",
                Map.of("email", "admin@blogs.local"), Instant.now()
        );

        AuditLogJpaEntity entity = mapper.toEntity(log);
        AuditLog back = mapper.toDomain(entity);

        assertThat(back.id()).isEqualTo(log.id());
        assertThat(back.action()).isEqualTo("admin_password_changed");
        assertThat(back.metadata()).containsEntry("email", "admin@blogs.local");
    }

    @Test
    void handlesNullInputs() {
        assertThat(mapper.toEntity((UserAccount) null)).isNull();
        assertThat(mapper.toDomain((UserAccountJpaEntity) null)).isNull();
        assertThat(mapper.toEntity((AuditLog) null)).isNull();
        assertThat(mapper.toDomain((AuditLogJpaEntity) null)).isNull();
    }
}
