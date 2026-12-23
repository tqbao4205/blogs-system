package com.blogs.blog.posts.application.usecase;

import com.blogs.blog.posts.application.port.BlogEventPublisherPort;
import com.blogs.blog.posts.application.query.PostDetailResult;
import com.blogs.blog.posts.domain.event.PostPublishedEvent;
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
 * UC-34: Xuất bản bài viết ngay, bắn PostPublishedEvent qua Outbox và xóa cache.
 */
@Service
@RequiredArgsConstructor
public class PublishPostUseCase {

    private final PostRepository postRepository;
    private final BlogEventPublisherPort eventPublisherPort;
    private final SafeCacheService safeCacheService;

    @Transactional
    public PostDetailResult execute(UUID postId) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new PostNotFoundException(postId.toString()));

        post.publish(Instant.now());
        Post saved = postRepository.save(post);

        eventPublisherPort.publishPostPublished(new PostPublishedEvent(
                UUID.randomUUID(),
                saved.getId(),
                saved.getAuthorId(),
                saved.getTitle(),
                saved.getSlug(),
                saved.getExcerpt(),
                saved.getPublishedAt()
        ));

        safeCacheService.evict(UpdatePostUseCase.PUBLIC_POSTS_HOME_CACHE_KEY);
        safeCacheService.evict(UpdatePostUseCase.PUBLIC_POST_SLUG_CACHE_PREFIX + saved.getSlug());
        return PostDetailResult.from(saved);
    }
}
