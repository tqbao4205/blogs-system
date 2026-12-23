package com.blogs.blog.posts.application.usecase;

import com.blogs.blog.posts.application.command.CreatePostCommand;
import com.blogs.blog.posts.application.query.PostDetailResult;
import com.blogs.blog.posts.domain.exception.PostSlugAlreadyExistsException;
import com.blogs.blog.posts.domain.model.Post;
import com.blogs.blog.posts.domain.model.PostRevision;
import com.blogs.blog.posts.domain.repository.PostRepository;
import com.blogs.blog.posts.domain.repository.PostRevisionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

/**
 * UC-31: Tạo bản nháp bài viết mới (DRAFT) và tự động tạo Revision snapshot #1 (UC-38).
 */
@Service
@RequiredArgsConstructor
public class CreatePostUseCase {

    private final PostRepository postRepository;
    private final PostRevisionRepository postRevisionRepository;

    @Transactional
    public PostDetailResult execute(CreatePostCommand command) {
        Instant now = Instant.now();
        Post post = Post.createDraft(
                command.authorId(),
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

        if (postRepository.existsBySlug(post.getSlug())) {
            throw new PostSlugAlreadyExistsException(post.getSlug());
        }

        Post saved = postRepository.save(post);
        postRevisionRepository.save(PostRevision.snapshot(saved, command.authorId(), 1, now));
        return PostDetailResult.from(saved);
    }
}
