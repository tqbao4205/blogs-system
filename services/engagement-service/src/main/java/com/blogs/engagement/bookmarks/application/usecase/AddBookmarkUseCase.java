package com.blogs.engagement.bookmarks.application.usecase;

import com.blogs.engagement.bookmarks.application.query.BookmarkResult;
import com.blogs.engagement.bookmarks.domain.model.Bookmark;
import com.blogs.engagement.bookmarks.domain.repository.BookmarkRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

/**
 * UC-18: Lưu bài viết vào danh sách bookmark của độc giả (idempotent).
 */
@Service
@RequiredArgsConstructor
public class AddBookmarkUseCase {

    private final BookmarkRepository bookmarkRepository;

    @Transactional
    public BookmarkResult execute(UUID userId, UUID postId) {
        Bookmark bookmark = bookmarkRepository.findByUserIdAndPostId(userId, postId)
                .orElseGet(() -> bookmarkRepository.save(Bookmark.create(userId, postId, Instant.now())));
        return BookmarkResult.from(bookmark);
    }
}
