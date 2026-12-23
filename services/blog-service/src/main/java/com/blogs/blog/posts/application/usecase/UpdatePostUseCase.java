package com.blogs.blog.posts.application.usecase;

import com.blogs.blog.posts.application.command.UpdatePostCommand;
import com.blogs.blog.posts.application.query.PostDetailResult;
import com.blogs.blog.posts.domain.exception.PostNotFoundException;
import com.blogs.blog.posts.domain.exception.PostSlugAlreadyExistsException;
import com.blogs.blog.posts.domain.model.Post;
import com.blogs.blog.posts.domain.model.PostRevision;
import com.blogs.blog.posts.domain.repository.PostRepository;
import com.blogs.blog.posts.domain.repository.PostRevisionRepository;
import com.blogs.common.redis.SafeCacheService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

/**
 * UC-32: Cập nhật nội dung bài viết, tự động tạo Revision snapshot mới (UC-38),
 * tự cắt giữ tối đa maxRevisions bản gần nhất, và xóa cache chi tiết bài viết.
 */
@Service
@RequiredArgsConstructor
public class UpdatePostUseCase {

    public static final String PUBLIC_POST_SLUG_CACHE_PREFIX = "blog:posts:slug:";
    public static final String PUBLIC_POSTS_HOME_CACHE_KEY = "blog:posts:public:home";

    private final PostRepository postRepository;
    private final PostRevisionRepository postRevisionRepository;
    private final SafeCacheService safeCacheService;

    @Value("${app.posts.max-revisions:10}")
    private int maxRevisions = 10;

    @Transactional
    public PostDetailResult execute(UpdatePostCommand command) {
        Post post = postRepository.findById(command.postId())
                .orElseThrow(() -> new PostNotFoundException(command.postId().toString()));

        String oldSlug = post.getSlug();
        Instant now = Instant.now();

        post.updateContent(
                command.title(),
                command.slug(),
                command.excerpt(),
                command.contentMarkdown(),
                command.contentHtml(),
                command.coverImageUrl(),
                command.featured(),
                command.metaTitle(),
                command.metaDescription(),
                command.ogImageUrl(),
                command.tagIds(),
                now
        );

        if (postRepository.existsBySlugAndIdNot(post.getSlug(), post.getId())) {
            throw new PostSlugAlreadyExistsException(post.getSlug());
        }

        Post saved = postRepository.save(post);
        int nextRevision = postRevisionRepository.findMaxRevisionNumber(saved.getId()) + 1;
        postRevisionRepository.save(PostRevision.snapshot(saved, command.editorId(), nextRevision, now));
        postRevisionRepository.pruneOldRevisions(saved.getId(), maxRevisions);

        safeCacheService.evict(PUBLIC_POSTS_HOME_CACHE_KEY);
        safeCacheService.evict(PUBLIC_POST_SLUG_CACHE_PREFIX + oldSlug);
        if (!oldSlug.equals(saved.getSlug())) {
            safeCacheService.evict(PUBLIC_POST_SLUG_CACHE_PREFIX + saved.getSlug());
        }

        return PostDetailResult.from(saved);
    }
}
