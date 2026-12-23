package com.blogs.blog.posts.application.usecase;

import com.blogs.blog.posts.application.query.PostDetailResult;
import com.blogs.blog.posts.domain.exception.PostNotFoundException;
import com.blogs.blog.posts.domain.model.Post;
import com.blogs.blog.posts.domain.repository.PostRepository;
import com.blogs.common.redis.SafeCacheService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

/**
 * UC-37: Xóa mềm bài viết (chuyển vào Thùng rác) và xóa cache ngay lập tức.
 */
@Service
@RequiredArgsConstructor
public class TrashPostUseCase {

    private final PostRepository postRepository;
    private final SafeCacheService safeCacheService;

    @Transactional
    public PostDetailResult execute(UUID postId) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new PostNotFoundException(postId.toString()));

        post.moveToTrash(Instant.now());
        Post saved = postRepository.save(post);

        safeCacheService.evict(UpdatePostUseCase.PUBLIC_POSTS_HOME_CACHE_KEY);
        safeCacheService.evict(UpdatePostUseCase.PUBLIC_POST_SLUG_CACHE_PREFIX + saved.getSlug());
        return PostDetailResult.from(saved);
    }
}
