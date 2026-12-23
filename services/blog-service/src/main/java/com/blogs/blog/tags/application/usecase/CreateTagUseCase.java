package com.blogs.blog.tags.application.usecase;

import com.blogs.blog.tags.application.command.CreateTagCommand;
import com.blogs.blog.tags.application.query.TagResult;
import com.blogs.blog.tags.domain.exception.TagAlreadyExistsException;
import com.blogs.blog.tags.domain.model.Tag;
import com.blogs.blog.tags.domain.repository.TagRepository;
import com.blogs.common.redis.SafeCacheService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

/**
 * UC-49: Tạo Tag mới. Tự sinh slug từ name nếu người dùng bỏ trống.
 */
@Service
@RequiredArgsConstructor
public class CreateTagUseCase {

    private final TagRepository tagRepository;
    private final SafeCacheService safeCacheService;

    @Transactional
    public TagResult execute(CreateTagCommand command) {
        Tag tag = Tag.create(command.name(), command.slug(), command.description(), Instant.now());

        if (tagRepository.existsByNameIgnoreCase(tag.getName())) {
            throw new TagAlreadyExistsException("Tag name already exists: " + tag.getName());
        }
        if (tagRepository.existsBySlug(tag.getSlug())) {
            throw new TagAlreadyExistsException("Tag slug already exists: " + tag.getSlug());
        }

        Tag saved = tagRepository.save(tag);
        safeCacheService.evict(GetPublicTagsUseCase.PUBLIC_TAGS_LIST_CACHE_KEY);
        safeCacheService.evict(GetPublicTagsUseCase.PUBLIC_TAG_SLUG_CACHE_PREFIX + saved.getSlug());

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
