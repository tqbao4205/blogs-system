package com.blogs.engagement.bookmarks.interfaces.rest;

import com.blogs.common.web.ApiResponse;
import com.blogs.engagement.bookmarks.application.query.BookmarkResult;
import com.blogs.engagement.bookmarks.application.usecase.AddBookmarkUseCase;
import com.blogs.engagement.bookmarks.interfaces.rest.dto.BookmarkResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/bookmarks")
@RequiredArgsConstructor
public class BookmarkController {

    private final AddBookmarkUseCase addBookmarkUseCase;

    /**
     * UC-18: Lưu bài viết vào danh sách bookmark của người dùng hiện tại.
     */
    @PostMapping("/{postId}")
    @PreAuthorize("hasAuthority('bookmark:write')")
    public ResponseEntity<ApiResponse<BookmarkResponse>> addBookmark(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID postId
    ) {
        UUID userId = UUID.fromString(jwt.getSubject());
        BookmarkResult result = addBookmarkUseCase.execute(userId, postId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Post bookmarked", BookmarkResponse.from(result)));
    }
}
