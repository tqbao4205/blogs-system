package com.blogs.engagement.bookmarks.interfaces.rest;

import com.blogs.engagement.bookmarks.application.query.BookmarkResult;
import com.blogs.engagement.bookmarks.application.usecase.AddBookmarkUseCase;
import com.blogs.engagement.bookmarks.application.usecase.ListBookmarksUseCase;
import com.blogs.engagement.bookmarks.application.usecase.RemoveBookmarkUseCase;
import com.blogs.engagement.bookmarks.interfaces.rest.dto.BookmarkResponse;
import com.blogs.common.web.ApiResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.jwt.Jwt;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BookmarkControllerTest {

    @Mock
    private AddBookmarkUseCase addBookmarkUseCase;
    @Mock
    private RemoveBookmarkUseCase removeBookmarkUseCase;
    @Mock
    private ListBookmarksUseCase listBookmarksUseCase;

    private Jwt jwtFor(UUID userId) {
        return Jwt.withTokenValue("token")
                .header("alg", "none")
                .subject(userId.toString())
                .build();
    }

    @Test
    void addRemoveAndListBookmarks_returnExpectedResponses() {
        BookmarkController controller = new BookmarkController(
                addBookmarkUseCase,
                removeBookmarkUseCase,
                listBookmarksUseCase
        );
        UUID userId = UUID.randomUUID();
        UUID postId = UUID.randomUUID();
        Instant now = Instant.parse("2026-12-23T10:00:00Z");
        Jwt jwt = jwtFor(userId);
        BookmarkResult result = new BookmarkResult(userId, postId, now);

        when(addBookmarkUseCase.execute(userId, postId)).thenReturn(result);
        when(listBookmarksUseCase.execute(userId)).thenReturn(List.of(result));

        ResponseEntity<ApiResponse<BookmarkResponse>> added = controller.addBookmark(jwt, postId);
        assertThat(added.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(added.getBody()).isNotNull();
        assertThat(added.getBody().data().postId()).isEqualTo(postId);

        ResponseEntity<ApiResponse<List<BookmarkResponse>>> listed = controller.listBookmarks(jwt);
        assertThat(listed.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(listed.getBody()).isNotNull();
        assertThat(listed.getBody().data()).hasSize(1);

        ResponseEntity<ApiResponse<Void>> removed = controller.removeBookmark(jwt, postId);
        assertThat(removed.getStatusCode()).isEqualTo(HttpStatus.OK);
        verify(removeBookmarkUseCase).execute(userId, postId);
    }
}
