package com.blogs.engagement.bookmarks.infrastructure.persistence.adapter;

import com.blogs.engagement.bookmarks.domain.model.Bookmark;
import com.blogs.engagement.bookmarks.domain.repository.BookmarkRepository;
import com.blogs.engagement.bookmarks.infrastructure.persistence.entity.BookmarkId;
import com.blogs.engagement.bookmarks.infrastructure.persistence.entity.BookmarkJpaEntity;
import com.blogs.engagement.bookmarks.infrastructure.persistence.repository.SpringDataBookmarkRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class BookmarkRepositoryAdapter implements BookmarkRepository {

    private final SpringDataBookmarkRepository springDataRepository;

    @Override
    public Optional<Bookmark> findByUserIdAndPostId(UUID userId, UUID postId) {
        return springDataRepository.findById(new BookmarkId(userId, postId))
                .map(e -> Bookmark.reconstitute(e.getUserId(), e.getPostId(), e.getCreatedAt()));
    }

    @Override
    public Bookmark save(Bookmark bookmark) {
        BookmarkJpaEntity entity = new BookmarkJpaEntity(
                bookmark.getUserId(),
                bookmark.getPostId(),
                bookmark.getCreatedAt()
        );
        BookmarkJpaEntity saved = springDataRepository.save(entity);
        return Bookmark.reconstitute(saved.getUserId(), saved.getPostId(), saved.getCreatedAt());
    }

    /**
     * Lấy toàn bộ bookmark của người dùng từ DB và tái tạo thành domain model Bookmark.
     */
    @Override
    public List<Bookmark> findAllByUserId(UUID userId) {
        return springDataRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(e -> Bookmark.reconstitute(e.getUserId(), e.getPostId(), e.getCreatedAt()))
                .toList();
    }

    /**
     * Xóa bản ghi bookmark theo khóa chính tổ hợp (userId, postId).
     */
    @Override
    public void deleteByUserIdAndPostId(UUID userId, UUID postId) {
        springDataRepository.deleteById(new BookmarkId(userId, postId));
    }
}
