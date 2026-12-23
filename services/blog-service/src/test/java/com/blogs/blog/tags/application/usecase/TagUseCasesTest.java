package com.blogs.blog.tags.application.usecase;

import com.blogs.blog.tags.application.command.CreateTagCommand;
import com.blogs.blog.tags.application.command.UpdateTagCommand;
import com.blogs.blog.tags.application.query.TagResult;
import com.blogs.blog.tags.domain.exception.TagAlreadyExistsException;
import com.blogs.blog.tags.domain.exception.TagNotFoundException;
import com.blogs.blog.tags.domain.model.Tag;
import com.blogs.blog.tags.domain.repository.TagRepository;
import com.blogs.blog.tags.domain.repository.TagRepository.TagWithPostCount;
import com.blogs.common.redis.SafeCacheService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TagUseCasesTest {

    @Mock
    private TagRepository tagRepository;

    @Mock
    private SafeCacheService safeCacheService;

    @InjectMocks
    private CreateTagUseCase createTagUseCase;

    @InjectMocks
    private UpdateTagUseCase updateTagUseCase;

    @InjectMocks
    private DeleteTagUseCase deleteTagUseCase;

    @InjectMocks
    private ListAdminTagsUseCase listAdminTagsUseCase;

    @InjectMocks
    private GetPublicTagsUseCase getPublicTagsUseCase;

    private final Instant now = Instant.parse("2026-12-23T00:00:00Z");

    @Test
    void createTag_shouldSaveAndEvictCaches() {
        when(tagRepository.existsByNameIgnoreCase("Spring Boot")).thenReturn(false);
        when(tagRepository.existsBySlug("spring-boot")).thenReturn(false);
        when(tagRepository.save(any(Tag.class))).thenAnswer(inv -> inv.getArgument(0));

        TagResult result = createTagUseCase.execute(new CreateTagCommand("Spring Boot", null, "Backend"));

        assertThat(result.name()).isEqualTo("Spring Boot");
        assertThat(result.slug()).isEqualTo("spring-boot");
        assertThat(result.postCount()).isZero();
        verify(safeCacheService).evict(GetPublicTagsUseCase.PUBLIC_TAGS_LIST_CACHE_KEY);
        verify(safeCacheService).evict(GetPublicTagsUseCase.PUBLIC_TAG_SLUG_CACHE_PREFIX + "spring-boot");
    }

    @Test
    void createTag_shouldThrowWhenDuplicateNameOrSlug() {
        when(tagRepository.existsByNameIgnoreCase("Java")).thenReturn(true);
        assertThatThrownBy(() -> createTagUseCase.execute(new CreateTagCommand("Java", null, null)))
                .isInstanceOf(TagAlreadyExistsException.class);

        when(tagRepository.existsByNameIgnoreCase("Java")).thenReturn(false);
        when(tagRepository.existsBySlug("java")).thenReturn(true);
        assertThatThrownBy(() -> createTagUseCase.execute(new CreateTagCommand("Java", null, null)))
                .isInstanceOf(TagAlreadyExistsException.class);
    }

    @Test
    void updateTag_shouldEvictOldAndNewSlugWhenChanged() {
        Tag existing = new Tag(UUID.randomUUID(), "Old", "old-slug", "desc", now, now);
        when(tagRepository.findById(existing.getId())).thenReturn(Optional.of(existing));
        when(tagRepository.existsByNameIgnoreCaseAndIdNot("New", existing.getId())).thenReturn(false);
        when(tagRepository.existsBySlugAndIdNot("new-slug", existing.getId())).thenReturn(false);
        when(tagRepository.save(any(Tag.class))).thenAnswer(inv -> inv.getArgument(0));

        TagResult updated = updateTagUseCase.execute(
                new UpdateTagCommand(existing.getId(), "New", "new-slug", "new desc")
        );

        assertThat(updated.name()).isEqualTo("New");
        assertThat(updated.slug()).isEqualTo("new-slug");
        verify(safeCacheService).evict(GetPublicTagsUseCase.PUBLIC_TAGS_LIST_CACHE_KEY);
        verify(safeCacheService).evict(GetPublicTagsUseCase.PUBLIC_TAG_SLUG_CACHE_PREFIX + "old-slug");
        verify(safeCacheService).evict(GetPublicTagsUseCase.PUBLIC_TAG_SLUG_CACHE_PREFIX + "new-slug");
    }

    @Test
    void updateTag_shouldThrowOnNotFoundOrDuplicates() {
        UUID missingId = UUID.randomUUID();
        when(tagRepository.findById(missingId)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> updateTagUseCase.execute(new UpdateTagCommand(missingId, "A", null, null)))
                .isInstanceOf(TagNotFoundException.class);

        Tag existing = new Tag(UUID.randomUUID(), "Old", "old", null, now, now);
        when(tagRepository.findById(existing.getId())).thenReturn(Optional.of(existing));
        when(tagRepository.existsByNameIgnoreCaseAndIdNot("Dup", existing.getId())).thenReturn(true);
        assertThatThrownBy(() -> updateTagUseCase.execute(new UpdateTagCommand(existing.getId(), "Dup", null, null)))
                .isInstanceOf(TagAlreadyExistsException.class);

        when(tagRepository.existsByNameIgnoreCaseAndIdNot("Dup", existing.getId())).thenReturn(false);
        when(tagRepository.existsBySlugAndIdNot("dup", existing.getId())).thenReturn(true);
        assertThatThrownBy(() -> updateTagUseCase.execute(new UpdateTagCommand(existing.getId(), "Dup", null, null)))
                .isInstanceOf(TagAlreadyExistsException.class);
    }

    @Test
    void deleteTag_shouldDeleteAndEvictCaches() {
        Tag existing = new Tag(UUID.randomUUID(), "Temp", "temp", null, now, now);
        when(tagRepository.findById(existing.getId())).thenReturn(Optional.of(existing));

        deleteTagUseCase.execute(existing.getId());

        verify(tagRepository).deleteById(existing.getId());
        verify(safeCacheService).evict(GetPublicTagsUseCase.PUBLIC_TAGS_LIST_CACHE_KEY);
        verify(safeCacheService).evict(GetPublicTagsUseCase.PUBLIC_TAG_SLUG_CACHE_PREFIX + "temp");
    }

    @Test
    void deleteTag_shouldThrowWhenNotFound() {
        UUID id = UUID.randomUUID();
        when(tagRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> deleteTagUseCase.execute(id))
                .isInstanceOf(TagNotFoundException.class);
    }

    @Test
    void listAdminTags_shouldClampPaginationAndSort() {
        Tag tag = new Tag(UUID.randomUUID(), "News", "news", null, now, now);
        when(tagRepository.findAllForAdmin("ne", "posts_count_desc", 1, 100))
                .thenReturn(List.of(new TagWithPostCount(tag, 5L)));

        List<TagResult> results = listAdminTagsUseCase.execute("  ne  ", "posts_count_desc", 0, 500);

        assertThat(results).hasSize(1);
        assertThat(results.getFirst().postCount()).isEqualTo(5L);
    }

    @Test
    @SuppressWarnings("unchecked")
    void getPublicTags_shouldLoadFromRepositoryThroughCache() {
        Tag tag = new Tag(UUID.randomUUID(), "Tech", "tech", "Tech desc", now, now);
        when(tagRepository.findPublicTagsWithPostCount())
                .thenReturn(List.of(new TagWithPostCount(tag, 3L)));
        when(tagRepository.findBySlug("tech")).thenReturn(Optional.of(tag));
        when(tagRepository.findBySlug("missing")).thenReturn(Optional.empty());

        when(safeCacheService.getOrLoad(anyString(), any(Class.class), any(Duration.class), any(Supplier.class)))
                .thenAnswer(inv -> {
                    Supplier<?> loader = inv.getArgument(3);
                    return Optional.ofNullable(loader.get());
                });

        List<TagResult> all = getPublicTagsUseCase.listAll();
        assertThat(all).hasSize(1);
        assertThat(all.getFirst().slug()).isEqualTo("tech");

        TagResult found = getPublicTagsUseCase.getBySlug("tech");
        assertThat(found.name()).isEqualTo("Tech");

        assertThatThrownBy(() -> getPublicTagsUseCase.getBySlug("missing"))
                .isInstanceOf(TagNotFoundException.class);
    }
}
