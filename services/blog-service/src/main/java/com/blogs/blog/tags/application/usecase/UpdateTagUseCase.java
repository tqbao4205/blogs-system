package com.blogs.blog.tags.application.usecase;

import com.blogs.blog.tags.application.command.UpdateTagCommand;
import com.blogs.blog.tags.application.query.TagResult;
import com.blogs.blog.tags.domain.exception.TagAlreadyExistsException;
import com.blogs.blog.tags.domain.exception.TagNotFoundException;
import com.blogs.blog.tags.domain.model.Tag;
import com.blogs.blog.tags.domain.repository.TagRepository;
import com.blogs.common.redis.SafeCacheService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

/**
 * UC-50: Cập nhật thông tin Tag. Evict cả cache của slug cũ và slug mới.
 */
@Service
@RequiredArgsConstructor
public class UpdateTagUseCase {

    private final TagRepository tagRepository;
    private final SafeCacheService safeCacheService;

    @Transactional
    public TagResult execute(UpdateTagCommand command) {
        UUID id = command.id();
        Tag tag = tagRepository.findById(id)
                .orElseThrow(() -> new TagNotFoundException(id.toString()));

        String oldSlug = tag.getSlug();
        tag.update(command.name(), command.slug(), command.description(), Instant.now());

        if (tagRepository.existsByNameIgnoreCaseAndIdNot(tag.getName(), id)) {
            throw new TagAlreadyExistsException("Tag name already exists: " + tag.getName());
        }
        if (tagRepository.existsBySlugAndIdNot(tag.getSlug(), id)) {
            throw new TagAlreadyExistsException("Tag slug already exists: " + tag.getSlug());
        }

        Tag saved = tagRepository.save(tag);
        safeCacheService.evict(GetPublicTagsUseCase.PUBLIC_TAGS_LIST_CACHE_KEY);
        safeCacheService.evict(GetPublicTagsUseCase.PUBLIC_TAG_SLUG_CACHE_PREFIX + oldSlug);
        if (!oldSlug.equals(saved.getSlug())) {
            safeCacheService.evict(GetPublicTagsUseCase.PUBLIC_TAG_SLUG_CACHE_PREFIX + saved.getSlug());
        }

        return new TagResult(
                saved.getId(),
                saved.getName(),
                saved.getSlug(),
                saved.getDescription(),
                0L,
                saved.getCreatedAt(),
                saved.getUpdatedAt()
        );
    }
}
