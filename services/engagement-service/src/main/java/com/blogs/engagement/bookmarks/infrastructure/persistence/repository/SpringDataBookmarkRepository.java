package com.blogs.engagement.bookmarks.infrastructure.persistence.repository;

import com.blogs.engagement.bookmarks.infrastructure.persistence.entity.BookmarkId;
import com.blogs.engagement.bookmarks.infrastructure.persistence.entity.BookmarkJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataBookmarkRepository extends JpaRepository<BookmarkJpaEntity, BookmarkId> {
}
