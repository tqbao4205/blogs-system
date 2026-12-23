package com.blogs.blog.posts.domain.repository;

import com.blogs.blog.posts.domain.model.PostRevision;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Port (interface) truy xuất lịch sử phiên bản bài viết (UC-38 -> UC-41).
 */
public interface PostRevisionRepository {

    PostRevision save(PostRevision revision);

    /**
     * Lấy danh sách revision của 1 bài viết (mới nhất trước).
     */
    List<PostRevision> findByPostIdOrderByRevisionNumberDesc(UUID postId);

    Optional<PostRevision> findByIdAndPostId(UUID id, UUID postId);

    /**
     * Lấy số thứ tự phiên bản lớn nhất hiện có của bài viết (để tăng +1 khi tạo snapshot mới).
     */
    int findMaxRevisionNumber(UUID postId);

    /**
     * Giữ tối đa keepLatest revision mới nhất của bài viết và xóa các bản cũ hơn.
     */
    default void pruneOldRevisions(UUID postId, int keepLatest) {
    }
}
