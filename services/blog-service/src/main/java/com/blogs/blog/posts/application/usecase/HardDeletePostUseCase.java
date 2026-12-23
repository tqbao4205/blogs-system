package com.blogs.blog.posts.application.usecase;

import com.blogs.blog.media.application.port.MediaStoragePort;
import com.blogs.blog.media.infrastructure.persistence.entity.MediaAssetJpaEntity;
import com.blogs.blog.media.infrastructure.persistence.repository.SpringDataMediaAssetRepository;
import com.blogs.blog.posts.domain.exception.InvalidPostStateException;
import com.blogs.blog.posts.domain.exception.PostNotFoundException;
import com.blogs.blog.posts.domain.model.Post;
import com.blogs.blog.posts.domain.model.PostStatus;
import com.blogs.blog.posts.domain.repository.PostRepository;
import com.blogs.common.redis.SafeCacheService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * UC-37b: Xóa vĩnh viễn bài viết. Bắt buộc bài phải đang nằm trong Thùng rác (TRASHED).
 * Tự động xóa luôn các file media thuộc bài viết (theo post_id HOẶC URL trong coverImageUrl/contentHtml)
 * trên MinIO và DB để tránh rác, kể cả ảnh được upload trước khi Save bài mới.
 */
@Service
@RequiredArgsConstructor
public class HardDeletePostUseCase {

    private static final Pattern IMG_SRC_PATTERN = Pattern.compile("<img[^>]+src=[\"']([^\"']+)[\"']", Pattern.CASE_INSENSITIVE);

    private final PostRepository postRepository;
    private final SafeCacheService safeCacheService;
    private final SpringDataMediaAssetRepository mediaAssetRepository;
    private final MediaStoragePort mediaStoragePort;

    @Transactional
    public void execute(UUID postId) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new PostNotFoundException(postId.toString()));

        if (post.getStatus() != PostStatus.TRASHED) {
            throw new InvalidPostStateException("Only trashed posts can be permanently deleted. Move to trash first.");
        }

        // 1. Delete all media explicitly linked via post_id
        Set<UUID> deletedAssetIds = new LinkedHashSet<>();
        List<MediaAssetJpaEntity> assets = mediaAssetRepository.findByPostId(postId);
        for (MediaAssetJpaEntity asset : assets) {
            mediaStoragePort.delete(asset.getObjectKey());
            mediaAssetRepository.deleteById(asset.getId());
            deletedAssetIds.add(asset.getId());
        }

        // 2. Also delete any media referenced by URL (covers uploads made on /admin/posts/new before first Save)
        for (String url : extractImageUrls(post)) {
            mediaAssetRepository.findByUrl(url).ifPresent(asset -> {
                if (deletedAssetIds.add(asset.getId())) {
                    mediaStoragePort.delete(asset.getObjectKey());
                    mediaAssetRepository.deleteById(asset.getId());
                }
            });
        }

        postRepository.deleteById(postId);
        safeCacheService.evict(UpdatePostUseCase.PUBLIC_POSTS_HOME_CACHE_KEY);
        safeCacheService.evict(UpdatePostUseCase.PUBLIC_POST_SLUG_CACHE_PREFIX + post.getSlug());
    }

    private Set<String> extractImageUrls(Post post) {
        Set<String> urls = new LinkedHashSet<>();
        if (post.getCoverImageUrl() != null && !post.getCoverImageUrl().isBlank()) {
            urls.add(post.getCoverImageUrl().trim());
        }
        if (post.getContentHtml() != null && !post.getContentHtml().isBlank()) {
            Matcher matcher = IMG_SRC_PATTERN.matcher(post.getContentHtml());
            while (matcher.find()) {
                urls.add(matcher.group(1));
            }
        }
        return urls;
    }
}
