package com.blogs.blog.posts.application.usecase;

import com.blogs.blog.posts.application.command.SchedulePostCommand;
import com.blogs.blog.posts.application.query.PostDetailResult;
import com.blogs.blog.posts.domain.exception.PostNotFoundException;
import com.blogs.blog.posts.domain.model.Post;
import com.blogs.blog.posts.domain.repository.PostRepository;
import com.blogs.common.redis.SafeCacheService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

/**
 * UC-35: Hẹn giờ tự động xuất bản (ScheduledPostPublisherJob sẽ quét và publish khi đến giờ).
 */
@Service
@RequiredArgsConstructor
public class SchedulePostUseCase {

    private final PostRepository postRepository;
    private final SafeCacheService safeCacheService;

    @Transactional
    public PostDetailResult execute(SchedulePostCommand command) {
        Post post = postRepository.findById(command.postId())
                .orElseThrow(() -> new PostNotFoundException(command.postId().toString()));

        post.schedule(command.scheduledAt(), Instant.now());
        Post saved = postRepository.save(post);

        safeCacheService.evict(UpdatePostUseCase.PUBLIC_POSTS_HOME_CACHE_KEY);
        safeCacheService.evict(UpdatePostUseCase.PUBLIC_POST_SLUG_CACHE_PREFIX + saved.getSlug());
        return PostDetailResult.from(saved);
    }
}
