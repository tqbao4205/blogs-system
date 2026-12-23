package com.blogs.blog.posts.application.usecase;

import com.blogs.blog.posts.application.query.PostDetailResult;
import com.blogs.blog.posts.domain.exception.PostNotFoundException;
import com.blogs.blog.posts.domain.repository.PostRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * UC-33: Xem chi tiết hoặc Preview bài viết cho Admin (mọi trạng thái: DRAFT, SCHEDULED, PUBLISHED, TRASHED).
 */
@Service
@RequiredArgsConstructor
public class GetAdminPostUseCase {

    private final PostRepository postRepository;

    @Transactional(readOnly = true)
    public PostDetailResult execute(UUID postId) {
        return postRepository.findById(postId)
                .map(PostDetailResult::from)
                .orElseThrow(() -> new PostNotFoundException(postId.toString()));
    }
}
