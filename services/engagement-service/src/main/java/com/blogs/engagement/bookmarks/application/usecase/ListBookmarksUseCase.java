package com.blogs.engagement.bookmarks.application.usecase;

import com.blogs.engagement.bookmarks.application.query.BookmarkResult;
import com.blogs.engagement.bookmarks.domain.repository.BookmarkRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * UC-20: Xem danh sách các bài viết mà độc giả đã lưu (bookmark).
 */
@Service
@RequiredArgsConstructor
public class ListBookmarksUseCase {

    private final BookmarkRepository bookmarkRepository;

    /**
     * Truy vấn toàn bộ bookmark của người dùng theo thứ tự mới nhất trước
     * và chuyển đổi sang DTO kết quả (BookmarkResult).
     */
    @Transactional(readOnly = true)
    public List<BookmarkResult> execute(UUID userId) {
        return bookmarkRepository.findAllByUserId(userId).stream()
                .map(BookmarkResult::from)
                .toList();
    }
}
