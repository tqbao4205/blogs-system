package com.blogs.blog.tags.domain.model;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TagTest {

    private final Instant now = Instant.parse("2026-12-23T00:00:00Z");

    @Test
    void create_shouldAutoGenerateSlugAndNormalizeDescription() {
        Tag tag = Tag.create("  Công nghệ Web  ", "  ", "  Mô tả ngắn  ", now);

        assertThat(tag.getId()).isNotNull();
        assertThat(tag.getName()).isEqualTo("Công nghệ Web");
        assertThat(tag.getSlug()).isEqualTo("cong-nghe-web");
        assertThat(tag.getDescription()).isEqualTo("Mô tả ngắn");
        assertThat(tag.getCreatedAt()).isEqualTo(now);
        assertThat(tag.getUpdatedAt()).isEqualTo(now);
    }

    @Test
    void create_shouldUseCustomSlugAndNullBlankDescription() {
        Tag tag = Tag.create("Java", "Custom Slug!", "   ", now);

        assertThat(tag.getSlug()).isEqualTo("custom-slug");
        assertThat(tag.getDescription()).isNull();
    }

    @Test
    void update_shouldModifyFieldsAndTimestamp() {
        Tag tag = Tag.create("Old", null, "Old desc", now);
        Instant later = now.plusSeconds(60);

        tag.update("New Name", "new-slug", "New desc", later);

        assertThat(tag.getName()).isEqualTo("New Name");
        assertThat(tag.getSlug()).isEqualTo("new-slug");
        assertThat(tag.getDescription()).isEqualTo("New desc");
        assertThat(tag.getUpdatedAt()).isEqualTo(later);
    }

    @Test
    void create_shouldRejectInvalidNameSlugAndDescription() {
        assertThatThrownBy(() -> Tag.create("  ", null, null, now))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Tag.create("a".repeat(101), null, null, now))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Tag.create("Valid", "!!!", null, now))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Tag.create("Valid", "a".repeat(121), null, now))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Tag.create("Valid", null, "a".repeat(501), now))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
