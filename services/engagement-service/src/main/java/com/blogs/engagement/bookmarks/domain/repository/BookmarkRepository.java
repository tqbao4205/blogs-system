package com.blogs.engagement.bookmarks.domain.repository;

import com.blogs.engagement.bookmarks.domain.model.Bookmark;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BookmarkRepository {

    Optional<Bookmark> findByUserIdAndPostId(UUID userId, UUID postId);

    /**
     * Lấy danh sách bài viết đã lưu của người dùng (mới nhất trước).
     */
    List<Bookmark> findAllByUserId(UUID userId);

    Bookmark save(Bookmark bookmark);

    void deleteByUserIdAndPostId(UUID userId, UUID postId);
}
