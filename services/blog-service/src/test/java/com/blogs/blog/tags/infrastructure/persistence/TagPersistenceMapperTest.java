package com.blogs.blog.tags.infrastructure.persistence;

import com.blogs.blog.tags.domain.model.Tag;
import com.blogs.blog.tags.infrastructure.persistence.entity.TagJpaEntity;
import com.blogs.blog.tags.infrastructure.persistence.mapper.TagPersistenceMapper;
import com.blogs.blog.tags.infrastructure.persistence.mapper.TagPersistenceMapperImpl;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class TagPersistenceMapperTest {

    private final TagPersistenceMapper mapper = new TagPersistenceMapperImpl();
    private final Instant now = Instant.parse("2026-12-23T00:00:00Z");

    @Test
    void shouldMapBetweenDomainAndEntity() {
        Tag domain = new Tag(UUID.randomUUID(), "Spring", "spring", "Desc", now, now);

        TagJpaEntity entity = mapper.toEntity(domain);
        assertThat(entity.getId()).isEqualTo(domain.getId());
        assertThat(entity.getName()).isEqualTo("Spring");
        assertThat(entity.getSlug()).isEqualTo("spring");
        assertThat(entity.getDescription()).isEqualTo("Desc");

        Tag mappedBack = mapper.toDomain(entity);
        assertThat(mappedBack.getId()).isEqualTo(domain.getId());
        assertThat(mappedBack.getSlug()).isEqualTo("spring");
    }

    @Test
    void shouldHandleNullInputs() {
        assertThat(mapper.toEntity(null)).isNull();
        assertThat(mapper.toDomain(null)).isNull();
    }
}
