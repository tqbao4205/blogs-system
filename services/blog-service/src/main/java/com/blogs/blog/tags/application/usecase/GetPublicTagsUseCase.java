package com.blogs.blog.tags.application.usecase;

import com.blogs.blog.tags.application.query.TagResult;
import com.blogs.blog.tags.domain.exception.TagNotFoundException;
import com.blogs.blog.tags.domain.repository.TagRepository;
import com.blogs.common.redis.SafeCacheService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.Arrays;
import java.util.List;

/**
 * Use case đọc danh sách & chi tiết Tags công khai (có cache Redis chống stampede/penetration).
 */
@Service
@RequiredArgsConstructor
public class GetPublicTagsUseCase {

    public static final String PUBLIC_TAGS_LIST_CACHE_KEY = "blog:tags:public:list";
    public static final String PUBLIC_TAG_SLUG_CACHE_PREFIX = "blog:tags:slug:";
    private static final Duration TAG_CACHE_TTL = Duration.ofMinutes(10);

    private final TagRepository tagRepository;
    private final SafeCacheService safeCacheService;

    @Transactional(readOnly = true)
    public List<TagResult> listAll() {
        return safeCacheService.getOrLoad(
                        PUBLIC_TAGS_LIST_CACHE_KEY,
                        TagResult[].class,
                        TAG_CACHE_TTL,
                        () -> tagRepository.findPublicTagsWithPostCount()
                                .stream()
                                .map(item -> new TagResult(
                                        item.tag().getId(),
                                        item.tag().getName(),
                                        item.tag().getSlug(),
                                        item.tag().getDescription(),
                                        item.postCount(),
                                        item.tag().getCreatedAt(),
                                        item.tag().getUpdatedAt()
                                ))
                                .toArray(TagResult[]::new)
                )
                .map(Arrays::asList)
                .orElseGet(List::of);
    }

    @Transactional(readOnly = true)
    public TagResult getBySlug(String slug) {
        String key = PUBLIC_TAG_SLUG_CACHE_PREFIX + slug;
        return safeCacheService.getOrLoad(
                key,
                TagResult.class,
                TAG_CACHE_TTL,
                () -> tagRepository.findBySlug(slug)
                        .map(tag -> new TagResult(
                                tag.getId(),
                                tag.getName(),
                                tag.getSlug(),
                                tag.getDescription(),
                                0L,
                                tag.getCreatedAt(),
                                tag.getUpdatedAt()
                        ))
                        .orElse(null)
        ).orElseThrow(() -> new TagNotFoundException(slug));
    }
}
