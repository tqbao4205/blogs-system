package com.blogs.identity.shared.domain.event;

import com.blogs.identity.shared.domain.model.Email;
import com.blogs.identity.shared.domain.model.Permission;
import com.blogs.identity.shared.domain.model.Role;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DomainEventsAndValueObjectsTest {

    @Test
    void exposesEventMetadata() {
        UUID eventId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        Instant now = Instant.now();

        ProfileUpdatedEvent profileEvent = new ProfileUpdatedEvent(eventId, userId, "Alice", "url", now);
        assertThat(profileEvent.eventType()).isEqualTo("PROFILE_UPDATED");
        assertThat(profileEvent.aggregateType()).isEqualTo("USER");
        assertThat(profileEvent.aggregateId()).isEqualTo(userId);

        AdminActionAuditedEvent auditEvent = new AdminActionAuditedEvent(eventId, userId, "admin_password_changed", now);
        assertThat(auditEvent.eventType()).isEqualTo("ADMIN_ACTION_AUDITED");
        assertThat(auditEvent.aggregateType()).isEqualTo("USER");
        assertThat(auditEvent.aggregateId()).isEqualTo(userId);
    }

    @Test
    void coversEmailAndRoleAndPermissionHelpers() {
        Email email = new Email("  Test@Example.com ");
        assertThat(email.toString()).isEqualTo("test@example.com");
        assertThatThrownBy(() -> new Email("   ")).isInstanceOf(IllegalArgumentException.class);
        assertThat(Role.MEMBER.getPermissions()).contains(Permission.PROFILE_WRITE);
        assertThat(Permission.POST_WRITE.getAuthority()).isEqualTo("post:write");
    }
}
