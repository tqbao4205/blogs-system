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

import java.util.List;
import java.util.UUID;

/**
 * UC-37b: Xóa vĩnh viễn bài viết. Bắt buộc bài phải đang nằm trong Thùng rác (TRASHED).
 * Tự động xóa luôn các file media thuộc bài viết trên MinIO và DB để tránh rác.
 */
@Service
@RequiredArgsConstructor
public class HardDeletePostUseCase {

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

        List<MediaAssetJpaEntity> assets = mediaAssetRepository.findByPostId(postId);
        for (MediaAssetJpaEntity asset : assets) {
            mediaStoragePort.delete(asset.getObjectKey());
            mediaAssetRepository.deleteById(asset.getId());
        }

        postRepository.deleteById(postId);
        safeCacheService.evict(UpdatePostUseCase.PUBLIC_POSTS_HOME_CACHE_KEY);
        safeCacheService.evict(UpdatePostUseCase.PUBLIC_POST_SLUG_CACHE_PREFIX + post.getSlug());
    }
}
