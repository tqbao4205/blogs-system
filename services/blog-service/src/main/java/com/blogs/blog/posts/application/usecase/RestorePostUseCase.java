package com.blogs.blog.posts.application.usecase;

import com.blogs.blog.posts.application.query.PostDetailResult;
import com.blogs.blog.posts.domain.exception.PostNotFoundException;
import com.blogs.blog.posts.domain.model.Post;
import com.blogs.blog.posts.domain.repository.PostRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

/**
 * UC-37a: Khôi phục bài viết từ Thùng rác về trạng thái DRAFT.
 */
@Service
@RequiredArgsConstructor
public class RestorePostUseCase {

    private final PostRepository postRepository;

    @Transactional
    public PostDetailResult execute(UUID postId) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new PostNotFoundException(postId.toString()));

        post.restoreFromTrash(Instant.now());
        return PostDetailResult.from(postRepository.save(post));
    }
}
