package com.blogs.blog.application.service;

import com.blogs.blog.application.dto.tag.TagResult;
import com.blogs.blog.domain.exception.TagAlreadyExistsException;
import com.blogs.blog.domain.exception.TagNotFoundException;
import com.blogs.blog.domain.model.Tag;
import com.blogs.blog.domain.repository.TagRepository;
import com.blogs.common.redis.SafeCacheService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/**
 * Application Service điều phối các use case quản lý Tag (UC-48 -> UC-51)
 * và API đọc Tag công khai có cache Redis chống cache penetration/stampede.
 */
@Service
@RequiredArgsConstructor
public class TagApplicationService {

    private static final String PUBLIC_TAGS_LIST_CACHE_KEY = "blog:tags:public:list";
    private static final String PUBLIC_TAG_SLUG_CACHE_PREFIX = "blog:tags:slug:";
    private static final Duration TAG_CACHE_TTL = Duration.ofMinutes(10);

    private final TagRepository tagRepository;
    private final SafeCacheService safeCacheService;

    /**
     * UC-48: Lấy danh sách Tags cho Admin (lọc theo tên/slug, sắp xếp, phân trang).
     */
    @Transactional(readOnly = true)
    public List<TagResult> listTagsForAdmin(String query, String sort, int page, int limit) {
        int safePage = Math.max(page, 1);
        int safeLimit = Math.min(Math.max(limit, 1), 100);
        String safeQuery = query == null ? "" : query.trim();
        String safeSort = "posts_count_desc".equalsIgnoreCase(sort) ? "posts_count_desc" : "name_asc";

        return tagRepository.findAllForAdmin(safeQuery, safeSort, safePage, safeLimit)
                .stream()
                .map(item -> toResult(item.tag(), item.postCount()))
                .toList();
    }

    /**
     * UC-49: Tạo Tag mới. Tự sinh slug từ name nếu người dùng bỏ trống.
     */
    @Transactional
    public TagResult createTag(String name, String slug, String description) {
        Tag tag = Tag.create(name, slug, description, Instant.now());

        if (tagRepository.existsByNameIgnoreCase(tag.getName())) {
            throw new TagAlreadyExistsException("Tag name already exists: " + tag.getName());
        }
        if (tagRepository.existsBySlug(tag.getSlug())) {
            throw new TagAlreadyExistsException("Tag slug already exists: " + tag.getSlug());
        }

        Tag saved = tagRepository.save(tag);
        evictPublicTagCaches(saved.getSlug());
        return toResult(saved, 0L);
    }

    /**
     * UC-50: Cập nhật thông tin Tag. Evict cả cache của slug cũ và slug mới.
     */
    @Transactional
    public TagResult updateTag(UUID id, String name, String slug, String description) {
        Tag tag = tagRepository.findById(id)
                .orElseThrow(() -> new TagNotFoundException(id.toString()));

        String oldSlug = tag.getSlug();
        tag.update(name, slug, description, Instant.now());

        if (tagRepository.existsByNameIgnoreCaseAndIdNot(tag.getName(), id)) {
            throw new TagAlreadyExistsException("Tag name already exists: " + tag.getName());
        }
        if (tagRepository.existsBySlugAndIdNot(tag.getSlug(), id)) {
            throw new TagAlreadyExistsException("Tag slug already exists: " + tag.getSlug());
        }

        Tag saved = tagRepository.save(tag);
        evictPublicTagCaches(oldSlug);
        if (!oldSlug.equals(saved.getSlug())) {
            evictPublicTagCaches(saved.getSlug());
        }
        return toResult(saved, 0L);
    }

    /**
     * UC-51: Xóa Tag (chỉ xóa liên kết trong post_tags nhờ ON DELETE CASCADE, giữ nguyên bài viết).
     */
    @Transactional
    public void deleteTag(UUID id) {
        Tag tag = tagRepository.findById(id)
                .orElseThrow(() -> new TagNotFoundException(id.toString()));

        tagRepository.deleteById(id);
        evictPublicTagCaches(tag.getSlug());
    }

    /**
     * Lấy danh sách Tags công khai (chỉ tag có >= 1 bài viết PUBLISHED), có cache Redis.
     */
    @Transactional(readOnly = true)
    public List<TagResult> listPublicTags() {
        return safeCacheService.getOrLoad(
                        PUBLIC_TAGS_LIST_CACHE_KEY,
                        TagResult[].class,
                        TAG_CACHE_TTL,
                        () -> tagRepository.findPublicTagsWithPostCount()
                                .stream()
                                .map(item -> toResult(item.tag(), item.postCount()))
                                .toArray(TagResult[]::new)
                )
                .map(Arrays::asList)
                .orElseGet(List::of);
    }

    /**
     * Lấy chi tiết 1 Tag công khai theo slug, có cache Redis.
     */
    @Transactional(readOnly = true)
    public TagResult getPublicTagBySlug(String slug) {
        String key = PUBLIC_TAG_SLUG_CACHE_PREFIX + slug;
        return safeCacheService.getOrLoad(
                key,
                TagResult.class,
                TAG_CACHE_TTL,
                () -> tagRepository.findBySlug(slug)
                        .map(tag -> toResult(tag, 0L))
                        .orElse(null)
        ).orElseThrow(() -> new TagNotFoundException(slug));
    }

    private void evictPublicTagCaches(String slug) {
        safeCacheService.evict(PUBLIC_TAGS_LIST_CACHE_KEY);
        safeCacheService.evict(PUBLIC_TAG_SLUG_CACHE_PREFIX + slug);
    }

    private TagResult toResult(Tag tag, long postCount) {
        return new TagResult(
                tag.getId(),
                tag.getName(),
                tag.getSlug(),
                tag.getDescription(),
                postCount,
                tag.getCreatedAt(),
                tag.getUpdatedAt()
        );
    }
}
