package com.blogs.identity.domain.model;

import java.time.Instant;
import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public class UserAccount {
    private final UUID id;
    private final Email email;
    private String displayName;
    private final Role role;
    private AccountStatus status;
    private boolean emailVerified;
    private Instant emailVerifiedAt;
    private String bio;
    private String avatarUrl;
    private String slug;
    private Map<String, String> socialLinks;
    private Instant lastLoginAt;
    private final Instant createdAt;
    private Instant updatedAt;

    public UserAccount(
            UUID id,
            Email email,
            String displayName,
            Role role,
            AccountStatus status,
            boolean emailVerified,
            Instant emailVerifiedAt,
            String bio,
            String avatarUrl,
            String slug,
            Map<String, String> socialLinks,
            Instant lastLoginAt,
            Instant createdAt,
            Instant updatedAt
    ) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.email = Objects.requireNonNull(email, "email must not be null");
        this.displayName = validateDisplayName(displayName);
        this.role = Objects.requireNonNull(role, "role must not be null");
        this.status = Objects.requireNonNull(status, "status must not be null");
        this.emailVerified = emailVerified;
        this.emailVerifiedAt = emailVerifiedAt;
        this.bio = bio;
        this.avatarUrl = avatarUrl;
        this.slug = slug;
        this.socialLinks = socialLinks == null ? Map.of() : Collections.unmodifiableMap(socialLinks);
        this.lastLoginAt = lastLoginAt;
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt must not be null");
        this.updatedAt = Objects.requireNonNull(updatedAt, "updatedAt must not be null");
    }

    public static UserAccount registerMember(UUID keycloakUserId, Email email, String displayName, Instant now) {
        return new UserAccount(
                keycloakUserId,
                email,
                displayName,
                Role.MEMBER,
                AccountStatus.ACTIVE,
                false,
                null,
                null,
                null,
                null,
                Map.of(),
                null,
                now,
                now
        );
    }

    public void updateProfile(String displayName, String bio, String avatarUrl, Instant now) {
        this.displayName = validateDisplayName(displayName);
        if (bio != null && bio.length() > 300) {
            throw new IllegalArgumentException("Bio must not exceed 300 characters");
        }
        this.bio = bio;
        if (avatarUrl != null) {
            this.avatarUrl = avatarUrl;
        }
        this.updatedAt = now;
    }

    public void markEmailVerified(Instant now) {
        if (!this.emailVerified) {
            this.emailVerified = true;
            this.emailVerifiedAt = now;
            this.updatedAt = now;
        }
    }

    public void suspend(Instant now) {
        this.status = AccountStatus.SUSPENDED;
        this.updatedAt = now;
    }

    public void activate(Instant now) {
        this.status = AccountStatus.ACTIVE;
        this.updatedAt = now;
    }

    private static String validateDisplayName(String displayName) {
        if (displayName == null) {
            throw new IllegalArgumentException("Display name must not be null");
        }
        String trimmed = displayName.trim();
        if (trimmed.length() < 2 || trimmed.length() > 60) {
            throw new IllegalArgumentException("Display name must be between 2 and 60 characters");
        }
        return trimmed;
    }

    public UUID getId() { return id; }
    public Email getEmail() { return email; }
    public String getDisplayName() { return displayName; }
    public Role getRole() { return role; }
    public AccountStatus getStatus() { return status; }
    public boolean isEmailVerified() { return emailVerified; }
    public Instant getEmailVerifiedAt() { return emailVerifiedAt; }
    public String getBio() { return bio; }
    public String getAvatarUrl() { return avatarUrl; }
    public String getSlug() { return slug; }
    public Map<String, String> getSocialLinks() { return socialLinks; }
    public Instant getLastLoginAt() { return lastLoginAt; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
