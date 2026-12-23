package com.blogs.engagement.bookmarks.domain.repository;

import com.blogs.engagement.bookmarks.domain.model.Bookmark;

import java.util.Optional;
import java.util.UUID;

public interface BookmarkRepository {

    Optional<Bookmark> findByUserIdAndPostId(UUID userId, UUID postId);

    Bookmark save(Bookmark bookmark);
}
