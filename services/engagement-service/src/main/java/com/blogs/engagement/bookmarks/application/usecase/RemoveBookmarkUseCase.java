package com.blogs.engagement.bookmarks.application.usecase;

import com.blogs.engagement.bookmarks.domain.repository.BookmarkRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * UC-19: Bỏ lưu bài viết khỏi danh sách bookmark của độc giả.
 */
@Service
@RequiredArgsConstructor
public class RemoveBookmarkUseCase {

    private final BookmarkRepository bookmarkRepository;

    /**
     * Xóa cặp (userId, postId) khỏi bảng bookmarks.
     * Thao tác có tính idempotent: nếu bài viết chưa được bookmark thì vẫn không báo lỗi.
     */
    @Transactional
    public void execute(UUID userId, UUID postId) {
        bookmarkRepository.deleteByUserIdAndPostId(userId, postId);
    }
}
