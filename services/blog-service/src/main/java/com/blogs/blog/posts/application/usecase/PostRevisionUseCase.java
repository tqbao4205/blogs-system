package com.blogs.blog.posts.application.usecase;

import com.blogs.blog.posts.application.query.PostDetailResult;
import com.blogs.blog.posts.application.query.PostRevisionResult;
import com.blogs.blog.posts.domain.exception.PostNotFoundException;
import com.blogs.blog.posts.domain.model.Post;
import com.blogs.blog.posts.domain.model.PostRevision;
import com.blogs.blog.posts.domain.repository.PostRepository;
import com.blogs.blog.posts.domain.repository.PostRevisionRepository;
import com.blogs.common.redis.SafeCacheService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Quản lý lịch sử phiên bản bài viết (UC-39 -> UC-41).
 */
@Service
@RequiredArgsConstructor
public class PostRevisionUseCase {

    private final PostRepository postRepository;
    private final PostRevisionRepository postRevisionRepository;
    private final SafeCacheService safeCacheService;

    @Transactional(readOnly = true)
    public List<PostRevisionResult> listRevisions(UUID postId) {
        return postRevisionRepository.findByPostIdOrderByRevisionNumberDesc(postId)
                .stream()
                .map(PostRevisionResult::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public PostRevisionResult getRevision(UUID postId, UUID revisionId) {
        return postRevisionRepository.findByIdAndPostId(revisionId, postId)
                .map(PostRevisionResult::from)
                .orElseThrow(() -> new PostNotFoundException("Revision " + revisionId));
    }

    @Transactional
    public PostDetailResult restoreRevision(UUID postId, UUID revisionId, UUID editorId, String renderedHtml) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new PostNotFoundException(postId.toString()));

        PostRevision revision = postRevisionRepository.findByIdAndPostId(revisionId, postId)
                .orElseThrow(() -> new PostNotFoundException("Revision " + revisionId));

        Instant now = Instant.now();
        post.restoreRevisionContent(revision.title(), revision.excerpt(), revision.contentMarkdown(), renderedHtml, now);

        Post saved = postRepository.save(post);
        int nextRev = postRevisionRepository.findMaxRevisionNumber(postId) + 1;
        postRevisionRepository.save(PostRevision.snapshot(saved, editorId, nextRev, now));

        safeCacheService.evict(UpdatePostUseCase.PUBLIC_POSTS_HOME_CACHE_KEY);
        safeCacheService.evict(UpdatePostUseCase.PUBLIC_POST_SLUG_CACHE_PREFIX + saved.getSlug());
        return PostDetailResult.from(saved);
    }
}
