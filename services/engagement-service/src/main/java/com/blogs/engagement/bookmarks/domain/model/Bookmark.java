package com.blogs.engagement.bookmarks.domain.model;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public final class Bookmark {

    private final UUID userId;
    private final UUID postId;
    private final Instant createdAt;

    private Bookmark(UUID userId, UUID postId, Instant createdAt) {
        this.userId = Objects.requireNonNull(userId, "userId must not be null");
        this.postId = Objects.requireNonNull(postId, "postId must not be null");
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt must not be null");
    }

    public static Bookmark create(UUID userId, UUID postId, Instant now) {
        return new Bookmark(userId, postId, now);
    }

    public static Bookmark reconstitute(UUID userId, UUID postId, Instant createdAt) {
        return new Bookmark(userId, postId, createdAt);
    }

    public UUID getUserId() {
        return userId;
    }

    public UUID getPostId() {
        return postId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
