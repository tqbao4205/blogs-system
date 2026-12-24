package com.blogs.identity.shared.domain.model;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class UserAccountTest {

    @Test
    void registersMemberAndUpdatesProfile() {
        UUID id = UUID.randomUUID();
        Instant now = Instant.now();
        UserAccount user = UserAccount.registerMember(id, new Email("  Alice@Example.COM "), " Alice ", now);

        assertThat(user.getEmail().value()).isEqualTo("alice@example.com");
        assertThat(user.getDisplayName()).isEqualTo("Alice");
        assertThat(user.getRole()).isEqualTo(Role.MEMBER);
        assertThat(user.getStatus()).isEqualTo(AccountStatus.ACTIVE);
        assertThat(user.isEmailVerified()).isFalse();

        user.updateProfile("Alice Updated", "Hello bio", "http://minio/avatar.webp", now.plusSeconds(10));
        assertThat(user.getDisplayName()).isEqualTo("Alice Updated");
        assertThat(user.getBio()).isEqualTo("Hello bio");
        assertThat(user.getAvatarUrl()).isEqualTo("http://minio/avatar.webp");

        user.markEmailVerified(now.plusSeconds(20));
        assertThat(user.isEmailVerified()).isTrue();
        assertThat(user.getEmailVerifiedAt()).isNotNull();

        user.suspend(now.plusSeconds(30));
        assertThat(user.getStatus()).isEqualTo(AccountStatus.SUSPENDED);
        user.activate(now.plusSeconds(40));
        assertThat(user.getStatus()).isEqualTo(AccountStatus.ACTIVE);
    }

    @Test
    void rejectsInvalidDisplayNameAndBio() {
        UserAccount user = UserAccount.registerMember(UUID.randomUUID(), new Email("a@b.com"), "Valid", Instant.now());

        assertThatThrownBy(() -> user.updateProfile("A", null, null, Instant.now()))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> user.updateProfile("Valid", "x".repeat(301), null, Instant.now()))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void mapsRolePermissions() {
        assertThat(Role.MEMBER.hasPermission(Permission.PROFILE_WRITE)).isTrue();
        assertThat(Role.MEMBER.hasPermission(Permission.POST_WRITE)).isFalse();
        assertThat(Role.ADMIN.hasPermission(Permission.POST_WRITE)).isTrue();
        assertThat(Role.ADMIN.hasPermission(Permission.USER_MANAGE)).isTrue();
    }
}
