package com.blogs.engagement.bookmarks.domain.model;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class BookmarkTest {

    @Test
    void createAndReconstitute_preserveFields() {
        UUID userId = UUID.randomUUID();
        UUID postId = UUID.randomUUID();
        Instant now = Instant.parse("2026-12-23T10:00:00Z");

        Bookmark created = Bookmark.create(userId, postId, now);
        assertThat(created.getUserId()).isEqualTo(userId);
        assertThat(created.getPostId()).isEqualTo(postId);
        assertThat(created.getCreatedAt()).isEqualTo(now);

        Bookmark reconstituted = Bookmark.reconstitute(userId, postId, now);
        assertThat(reconstituted.getUserId()).isEqualTo(userId);
        assertThat(reconstituted.getPostId()).isEqualTo(postId);
        assertThat(reconstituted.getCreatedAt()).isEqualTo(now);
    }

    @Test
    void create_withNullFields_throwsNullPointerException() {
        UUID id = UUID.randomUUID();
        Instant now = Instant.now();

        assertThatThrownBy(() -> Bookmark.create(null, id, now))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("userId");
        assertThatThrownBy(() -> Bookmark.create(id, null, now))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("postId");
        assertThatThrownBy(() -> Bookmark.create(id, id, null))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("createdAt");
    }
}
