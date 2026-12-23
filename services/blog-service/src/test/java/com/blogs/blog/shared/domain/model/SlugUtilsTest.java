package com.blogs.blog.shared.domain.model;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class SlugUtilsTest {

    @Test
    void toSlug_shouldConvertVietnameseAndSymbols() {
        assertThat(SlugUtils.toSlug("  Công nghệ Web & Đời sống!  "))
                .isEqualTo("cong-nghe-web-doi-song");
    }

    @Test
    void toSlug_shouldHandleNullAndBlank() {
        assertThat(SlugUtils.toSlug(null)).isEmpty();
        assertThat(SlugUtils.toSlug("   ")).isEmpty();
    }

    @Test
    void toSlug_shouldCollapseHyphensAndTrimEdges() {
        assertThat(SlugUtils.toSlug("---Spring___Boot---2026---"))
                .isEqualTo("spring-boot-2026");
    }
}
