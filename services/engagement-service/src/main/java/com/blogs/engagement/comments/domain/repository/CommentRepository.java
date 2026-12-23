package com.blogs.engagement.comments.domain.repository;

import com.blogs.engagement.comments.domain.model.Comment;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Port repository ở tầng domain cho entity Comment.
 */
public interface CommentRepository {

    /**
     * Lấy toàn bộ bình luận đang hiển thị (VISIBLE) của một bài viết, sắp xếp theo thời gian tăng dần.
     */
    List<Comment> findVisibleByPostId(UUID postId);

    /**
     * Tìm một bình luận theo ID (dùng để kiểm tra bình luận cha khi reply cấp 2, sửa, xóa...).
     */
    Optional<Comment> findById(UUID id);

    /**
     * Lưu mới hoặc cập nhật một bình luận vào database.
     */
    Comment save(Comment comment);
}
