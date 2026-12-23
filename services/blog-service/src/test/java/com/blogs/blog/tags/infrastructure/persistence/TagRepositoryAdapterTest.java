package com.blogs.blog.tags.infrastructure.persistence;

import com.blogs.blog.tags.domain.model.Tag;
import com.blogs.blog.tags.domain.repository.TagRepository.TagWithPostCount;
import com.blogs.blog.tags.infrastructure.persistence.adapter.TagRepositoryAdapter;
import com.blogs.blog.tags.infrastructure.persistence.entity.TagJpaEntity;
import com.blogs.blog.tags.infrastructure.persistence.mapper.TagPersistenceMapper;
import com.blogs.blog.tags.infrastructure.persistence.repository.SpringDataTagRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TagRepositoryAdapterTest {

    @Mock
    private SpringDataTagRepository springDataTagRepository;

    @Mock
    private TagPersistenceMapper mapper;

    @InjectMocks
    private TagRepositoryAdapter adapter;

    private final Instant now = Instant.parse("2026-12-23T00:00:00Z");

    @Test
    void crudMethods_shouldDelegateToSpringDataRepository() {
        UUID id = UUID.randomUUID();
        Tag tag = new Tag(id, "Java", "java", "desc", now, now);
        TagJpaEntity entity = new TagJpaEntity(id, "Java", "java", "desc", now, now);

        when(mapper.toEntity(tag)).thenReturn(entity);
        when(springDataTagRepository.save(entity)).thenReturn(entity);
        when(mapper.toDomain(entity)).thenReturn(tag);
        when(springDataTagRepository.findById(id)).thenReturn(Optional.of(entity));
        when(springDataTagRepository.findBySlug("java")).thenReturn(Optional.of(entity));
        when(springDataTagRepository.existsBySlug("java")).thenReturn(true);
        when(springDataTagRepository.existsBySlugAndIdNot("java", id)).thenReturn(false);
        when(springDataTagRepository.existsByNameIgnoreCase("Java")).thenReturn(true);
        when(springDataTagRepository.existsByNameIgnoreCaseAndIdNot("Java", id)).thenReturn(false);
        when(springDataTagRepository.countForAdmin("")).thenReturn(1L);

        assertThat(adapter.save(tag)).isEqualTo(tag);
        assertThat(adapter.findById(id)).contains(tag);
        assertThat(adapter.findBySlug("java")).contains(tag);
        assertThat(adapter.existsBySlug("java")).isTrue();
        assertThat(adapter.existsBySlugAndIdNot("java", id)).isFalse();
        assertThat(adapter.existsByNameIgnoreCase("Java")).isTrue();
        assertThat(adapter.existsByNameIgnoreCaseAndIdNot("Java", id)).isFalse();
        assertThat(adapter.countForAdmin(null)).isEqualTo(1L);

        adapter.deleteById(id);
        verify(springDataTagRepository).deleteById(id);
    }

    @Test
    void findAllForAdminAndPublic_shouldMapRawRows() {
        UUID id1 = UUID.randomUUID();
        UUID id2 = UUID.randomUUID();
        Object[] row1 = {id1, "Java", "java", "desc", Timestamp.from(now), now, 4L};
        Object[] row2 = {id2, "Empty", "empty", null, "unknown", null, null};

        when(springDataTagRepository.findAllForAdminRaw("", "name_asc", 10, 0))
                .thenReturn(List.of(row1, row2));
        when(springDataTagRepository.findPublicTagsRaw())
                .thenReturn(List.<Object[]>of(row1));

        List<TagWithPostCount> adminList = adapter.findAllForAdmin(null, "name_asc", 1, 10);
        assertThat(adminList).hasSize(2);
        assertThat(adminList.getFirst().postCount()).isEqualTo(4L);
        assertThat(adminList.getFirst().tag().getCreatedAt()).isEqualTo(now);
        assertThat(adminList.get(1).postCount()).isZero();

        List<TagWithPostCount> publicList = adapter.findPublicTagsWithPostCount();
        assertThat(publicList).hasSize(1);
        assertThat(publicList.getFirst().tag().getSlug()).isEqualTo("java");
    }
}
