package com.blogs.blog.posts.infrastructure.scheduler;

import com.blogs.blog.posts.application.usecase.PublishPostUseCase;
import com.blogs.blog.posts.domain.model.Post;
import com.blogs.blog.posts.domain.repository.PostRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;

/**
 * UC-71: Background worker tự động quét các bài viết SCHEDULED đã đến giờ hẹn
 * và gọi PublishPostUseCase để xuất bản (kèm bắn event Outbox & xóa cache).
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ScheduledPostPublisherJob {

    private final PostRepository postRepository;
    private final PublishPostUseCase publishPostUseCase;

    @Scheduled(fixedDelayString = "${app.posts.scheduler-delay-ms:30000}")
    public void publishDuePosts() {
        List<Post> duePosts = postRepository.findDueScheduledPosts(Instant.now());
        for (Post post : duePosts) {
            try {
                publishPostUseCase.execute(post.getId());
                log.info("Auto-published scheduled postId={} slug={}", post.getId(), post.getSlug());
            } catch (Exception e) {
                log.error("Failed to auto-publish scheduled postId={}", post.getId(), e);
            }
        }
    }
}
