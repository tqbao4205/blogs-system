package com.blogs.blog.posts.application.usecase;

import com.blogs.blog.posts.application.query.PostSummaryResult;
import com.blogs.blog.posts.domain.model.PostStatus;
import com.blogs.blog.posts.domain.repository.PostRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * UC-30: Xem & lọc danh sách bài viết cho Admin (theo trạng thái, tag, từ khóa, phân trang).
 */
@Service
@RequiredArgsConstructor
public class ListAdminPostsUseCase {

    private final PostRepository postRepository;

    @Transactional(readOnly = true)
    public List<PostSummaryResult> execute(PostStatus status, UUID tagId, String query, int page, int limit) {
        int safePage = Math.max(page, 1);
        int safeLimit = Math.min(Math.max(limit, 1), 100);
        String safeQuery = query == null ? "" : query.trim();

        return postRepository.findAllForAdmin(status, tagId, safeQuery, safePage, safeLimit)
                .stream()
                .map(PostSummaryResult::from)
                .toList();
    }
}
