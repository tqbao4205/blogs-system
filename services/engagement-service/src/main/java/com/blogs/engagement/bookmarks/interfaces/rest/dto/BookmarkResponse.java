package com.blogs.engagement.bookmarks.interfaces.rest.dto;

import com.blogs.engagement.bookmarks.application.query.BookmarkResult;

import java.time.Instant;
import java.util.UUID;

public record BookmarkResponse(
        UUID postId,
        Instant createdAt
) {
    public static BookmarkResponse from(BookmarkResult result) {
        return new BookmarkResponse(result.postId(), result.createdAt());
    }
}
