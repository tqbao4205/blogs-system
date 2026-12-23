package com.blogs.engagement.bookmarks.infrastructure.persistence.adapter;

import com.blogs.engagement.bookmarks.domain.model.Bookmark;
import com.blogs.engagement.bookmarks.infrastructure.persistence.entity.BookmarkId;
import com.blogs.engagement.bookmarks.infrastructure.persistence.entity.BookmarkJpaEntity;
import com.blogs.engagement.bookmarks.infrastructure.persistence.repository.SpringDataBookmarkRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BookmarkRepositoryAdapterTest {

    @Mock
    private SpringDataBookmarkRepository springDataRepository;

    @Test
    void findSaveListAndDelete_workCorrectly() {
        BookmarkRepositoryAdapter adapter = new BookmarkRepositoryAdapter(springDataRepository);
        UUID userId = UUID.randomUUID();
        UUID postId = UUID.randomUUID();
        Instant now = Instant.parse("2026-12-23T10:00:00Z");
        BookmarkJpaEntity entity = new BookmarkJpaEntity(userId, postId, now);

        when(springDataRepository.findById(new BookmarkId(userId, postId))).thenReturn(Optional.of(entity));
        when(springDataRepository.save(any(BookmarkJpaEntity.class))).thenReturn(entity);
        when(springDataRepository.findByUserIdOrderByCreatedAtDesc(userId)).thenReturn(List.of(entity));

        Optional<Bookmark> found = adapter.findByUserIdAndPostId(userId, postId);
        assertThat(found).isPresent();
        assertThat(found.get().getPostId()).isEqualTo(postId);

        Bookmark saved = adapter.save(Bookmark.create(userId, postId, now));
        assertThat(saved.getUserId()).isEqualTo(userId);

        List<Bookmark> list = adapter.findAllByUserId(userId);
        assertThat(list).hasSize(1);
        assertThat(list.get(0).getPostId()).isEqualTo(postId);

        adapter.deleteByUserIdAndPostId(userId, postId);
        verify(springDataRepository).deleteById(new BookmarkId(userId, postId));
    }
}
