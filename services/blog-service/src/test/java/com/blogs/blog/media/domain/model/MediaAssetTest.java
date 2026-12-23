package com.blogs.blog.media.domain.model;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MediaAssetTest {

    private final Instant now = Instant.parse("2026-12-23T00:00:00Z");
    private final UUID uploaderId = UUID.randomUUID();

    @Test
    void create_shouldNormalizeFields() {
        MediaAsset asset = MediaAsset.create(uploaderId, "  pic.png  ", "media/2026/12/a.png", "http://minio/a.png", "image/png", 1024, "  alt  ", now);
        assertThat(asset.getFileName()).isEqualTo("pic.png");
        assertThat(asset.getAltText()).isEqualTo("alt");
        assertThat(asset.getSizeBytes()).isEqualTo(1024);
    }

    @Test
    void create_shouldRejectInvalidSizeOrContentType() {
        assertThatThrownBy(() -> MediaAsset.create(uploaderId, "a.png", "k", "u", "image/png", 0, null, now))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> MediaAsset.create(uploaderId, "a.png", "k", "u", "image/png", MediaAsset.MAX_FILE_SIZE_BYTES + 1, null, now))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> MediaAsset.create(uploaderId, "a.svg", "k", "u", "image/svg+xml", 100, null, now))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
