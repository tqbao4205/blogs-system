package com.blogs.engagement.bookmarks.application.query;

import com.blogs.engagement.bookmarks.domain.model.Bookmark;

import java.time.Instant;
import java.util.UUID;

public record BookmarkResult(
        UUID userId,
        UUID postId,
        Instant createdAt
) {
    public static BookmarkResult from(Bookmark bookmark) {
        return new BookmarkResult(
                bookmark.getUserId(),
                bookmark.getPostId(),
                bookmark.getCreatedAt()
        );
    }
}
