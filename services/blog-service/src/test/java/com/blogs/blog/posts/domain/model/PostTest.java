package com.blogs.blog.posts.domain.model;

import com.blogs.blog.posts.domain.exception.InvalidPostStateException;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PostTest {

    private final Instant now = Instant.parse("2026-12-23T00:00:00Z");
    private final UUID authorId = UUID.randomUUID();

    @Test
    void createDraft_shouldAutoGenerateSlugAndReadingTime() {
        Post post = Post.createDraft(
                authorId,
                "Bài viết đầu tiên",
                " ",
                " Tóm tắt ",
                "word ".repeat(250),
                "<p>content</p>",
                " https://img/cover.png ",
                true,
                "Meta Title",
                "Meta Desc",
                null,
                Set.of(UUID.randomUUID()),
                now
        );

        assertThat(post.getStatus()).isEqualTo(PostStatus.DRAFT);
        assertThat(post.getSlug()).isEqualTo("bai-viet-dau-tien");
        assertThat(post.getExcerpt()).isEqualTo("Tóm tắt");
        assertThat(post.getCoverImageUrl()).isEqualTo("https://img/cover.png");
        assertThat(post.getReadingTimeMin()).isEqualTo(2);
        assertThat(post.isFeatured()).isTrue();
    }

    @Test
    void lifecycleTransitions_shouldWorkAndEnforceGuards() {
        Post post = Post.createDraft(authorId, "Title", "title", null, "", "", null, false, null, null, null, null, now);

        Instant future = now.plusSeconds(3600);
        post.schedule(future, now);
        assertThat(post.getStatus()).isEqualTo(PostStatus.SCHEDULED);
        assertThat(post.getScheduledAt()).isEqualTo(future);

        assertThatThrownBy(() -> post.schedule(now.minusSeconds(10), now))
                .isInstanceOf(IllegalArgumentException.class);

        post.publish(now.plusSeconds(10));
        assertThat(post.getStatus()).isEqualTo(PostStatus.PUBLISHED);
        assertThat(post.getPublishedAt()).isNotNull();
        assertThat(post.getScheduledAt()).isNull();

        post.unpublish(now.plusSeconds(20));
        assertThat(post.getStatus()).isEqualTo(PostStatus.DRAFT);

        assertThatThrownBy(() -> post.restoreFromTrash(now))
                .isInstanceOf(InvalidPostStateException.class);

        post.moveToTrash(now.plusSeconds(30));
        assertThat(post.getStatus()).isEqualTo(PostStatus.TRASHED);
        assertThat(post.getTrashedAt()).isNotNull();

        assertThatThrownBy(() -> post.publish(now))
                .isInstanceOf(InvalidPostStateException.class);
        assertThatThrownBy(() -> post.schedule(future, now))
                .isInstanceOf(InvalidPostStateException.class);
        assertThatThrownBy(() -> post.unpublish(now))
                .isInstanceOf(InvalidPostStateException.class);
        assertThatThrownBy(() -> post.updateContent("T", null, null, "", "", null, false, null, null, null, null, now))
                .isInstanceOf(InvalidPostStateException.class);
        assertThatThrownBy(() -> post.restoreRevisionContent("T", null, "", "", now))
                .isInstanceOf(InvalidPostStateException.class);

        post.restoreFromTrash(now.plusSeconds(40));
        assertThat(post.getStatus()).isEqualTo(PostStatus.DRAFT);
        assertThat(post.getTrashedAt()).isNull();

        post.restoreRevisionContent("Restored", "Rev excerpt", "hello world", "<p>hello world</p>", now.plusSeconds(50));
        assertThat(post.getTitle()).isEqualTo("Restored");
    }

    @Test
    void validation_shouldRejectInvalidTitleSlugAndExcerpt() {
        assertThatThrownBy(() -> Post.createDraft(authorId, "  ", null, null, "", "", null, false, null, null, null, null, now))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Post.createDraft(authorId, "a".repeat(256), null, null, "", "", null, false, null, null, null, null, now))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Post.createDraft(authorId, "Valid", "!!!", null, "", "", null, false, null, null, null, null, now))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Post.createDraft(authorId, "Valid", "a".repeat(281), null, "", "", null, false, null, null, null, null, now))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Post.createDraft(authorId, "Valid", null, "a".repeat(501), "", "", null, false, null, null, null, null, now))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
