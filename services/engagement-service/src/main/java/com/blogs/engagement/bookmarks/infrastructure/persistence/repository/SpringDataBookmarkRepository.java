package com.blogs.engagement.bookmarks.infrastructure.persistence.repository;

import com.blogs.engagement.bookmarks.infrastructure.persistence.entity.BookmarkId;
import com.blogs.engagement.bookmarks.infrastructure.persistence.entity.BookmarkJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SpringDataBookmarkRepository extends JpaRepository<BookmarkJpaEntity, BookmarkId> {

    /**
     * Lấy tất cả bookmark của một người dùng, sắp xếp mới nhất lên trước.
     */
    List<BookmarkJpaEntity> findByUserIdOrderByCreatedAtDesc(UUID userId);
}
