package com.blogs.blog.posts.application.usecase;

import com.blogs.blog.posts.domain.exception.InvalidPostStateException;
import com.blogs.blog.posts.domain.exception.PostNotFoundException;
import com.blogs.blog.posts.domain.model.Post;
import com.blogs.blog.posts.domain.model.PostStatus;
import com.blogs.blog.posts.domain.repository.PostRepository;
import com.blogs.common.redis.SafeCacheService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * UC-37b: Xóa vĩnh viễn bài viết. Bắt buộc bài phải đang nằm trong Thùng rác (TRASHED).
 */
@Service
@RequiredArgsConstructor
public class HardDeletePostUseCase {

    private final PostRepository postRepository;
    private final SafeCacheService safeCacheService;

    @Transactional
    public void execute(UUID postId) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new PostNotFoundException(postId.toString()));

        if (post.getStatus() != PostStatus.TRASHED) {
            throw new InvalidPostStateException("Only trashed posts can be permanently deleted. Move to trash first.");
        }

        postRepository.deleteById(postId);
        safeCacheService.evict(UpdatePostUseCase.PUBLIC_POSTS_HOME_CACHE_KEY);
        safeCacheService.evict(UpdatePostUseCase.PUBLIC_POST_SLUG_CACHE_PREFIX + post.getSlug());
    }
}
