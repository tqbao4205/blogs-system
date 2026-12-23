package com.blogs.engagement.bookmarks.application.usecase;

import com.blogs.engagement.bookmarks.application.query.BookmarkResult;
import com.blogs.engagement.bookmarks.domain.model.Bookmark;
import com.blogs.engagement.bookmarks.domain.repository.BookmarkRepository;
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
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BookmarkUseCasesTest {

    @Mock
    private BookmarkRepository bookmarkRepository;

    @Test
    void addBookmark_savesNewBookmarkWhenNotExists() {
        AddBookmarkUseCase useCase = new AddBookmarkUseCase(bookmarkRepository);
        UUID userId = UUID.randomUUID();
        UUID postId = UUID.randomUUID();

        when(bookmarkRepository.findByUserIdAndPostId(userId, postId)).thenReturn(Optional.empty());
        when(bookmarkRepository.save(any(Bookmark.class))).thenAnswer(inv -> inv.getArgument(0));

        BookmarkResult result = useCase.execute(userId, postId);

        assertThat(result.userId()).isEqualTo(userId);
        assertThat(result.postId()).isEqualTo(postId);
        assertThat(result.createdAt()).isNotNull();
        verify(bookmarkRepository).save(any(Bookmark.class));
    }

    @Test
    void addBookmark_returnsExistingBookmarkIdempotently() {
        AddBookmarkUseCase useCase = new AddBookmarkUseCase(bookmarkRepository);
        UUID userId = UUID.randomUUID();
        UUID postId = UUID.randomUUID();
        Instant existingTime = Instant.parse("2026-12-20T08:00:00Z");
        Bookmark existing = Bookmark.reconstitute(userId, postId, existingTime);

        when(bookmarkRepository.findByUserIdAndPostId(userId, postId)).thenReturn(Optional.of(existing));

        BookmarkResult result = useCase.execute(userId, postId);

        assertThat(result.userId()).isEqualTo(userId);
        assertThat(result.postId()).isEqualTo(postId);
        assertThat(result.createdAt()).isEqualTo(existingTime);
        verify(bookmarkRepository, never()).save(any());
    }

    @Test
    void removeBookmark_delegatesToRepository() {
        RemoveBookmarkUseCase useCase = new RemoveBookmarkUseCase(bookmarkRepository);
        UUID userId = UUID.randomUUID();
        UUID postId = UUID.randomUUID();

        useCase.execute(userId, postId);

        verify(bookmarkRepository).deleteByUserIdAndPostId(userId, postId);
    }

    @Test
    void listBookmarks_returnsMappedResultsInOrder() {
        ListBookmarksUseCase useCase = new ListBookmarksUseCase(bookmarkRepository);
        UUID userId = UUID.randomUUID();
        UUID post1 = UUID.randomUUID();
        UUID post2 = UUID.randomUUID();
        Instant t1 = Instant.parse("2026-12-23T10:00:00Z");
        Instant t2 = Instant.parse("2026-12-22T10:00:00Z");

        when(bookmarkRepository.findAllByUserId(userId)).thenReturn(List.of(
                Bookmark.reconstitute(userId, post1, t1),
                Bookmark.reconstitute(userId, post2, t2)
        ));

        List<BookmarkResult> results = useCase.execute(userId);

        assertThat(results).hasSize(2);
        assertThat(results.get(0).postId()).isEqualTo(post1);
        assertThat(results.get(1).postId()).isEqualTo(post2);
    }
}
