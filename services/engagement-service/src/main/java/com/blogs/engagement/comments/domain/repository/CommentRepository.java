package com.blogs.engagement.comments.domain.repository;

import com.blogs.engagement.comments.domain.model.Comment;

import java.util.List;
import java.util.UUID;

/**
 * Port repository ở tầng domain cho entity Comment.
 */
public interface CommentRepository {

    /**
     * Lấy toàn bộ bình luận đang hiển thị (VISIBLE) của một bài viết, sắp xếp theo thời gian tăng dần.
     */
    List<Comment> findVisibleByPostId(UUID postId);
}
