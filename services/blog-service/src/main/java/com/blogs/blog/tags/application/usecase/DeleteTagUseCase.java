package com.blogs.blog.tags.application.usecase;

import com.blogs.blog.tags.domain.exception.TagNotFoundException;
import com.blogs.blog.tags.domain.model.Tag;
import com.blogs.blog.tags.domain.repository.TagRepository;
import com.blogs.common.redis.SafeCacheService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * UC-51: Xóa Tag (chỉ xóa liên kết trong post_tags nhờ ON DELETE CASCADE, giữ nguyên bài viết).
 */
@Service
@RequiredArgsConstructor
public class DeleteTagUseCase {

    private final TagRepository tagRepository;
    private final SafeCacheService safeCacheService;

    @Transactional
    public void execute(UUID id) {
        Tag tag = tagRepository.findById(id)
                .orElseThrow(() -> new TagNotFoundException(id.toString()));

        tagRepository.deleteById(id);
        safeCacheService.evict(GetPublicTagsUseCase.PUBLIC_TAGS_LIST_CACHE_KEY);
        safeCacheService.evict(GetPublicTagsUseCase.PUBLIC_TAG_SLUG_CACHE_PREFIX + tag.getSlug());
    }
}
