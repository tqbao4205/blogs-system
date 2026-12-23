package com.blogs.engagement.bookmarks.interfaces.rest;

import com.blogs.common.web.ApiResponse;
import com.blogs.engagement.bookmarks.application.query.BookmarkResult;
import com.blogs.engagement.bookmarks.application.usecase.AddBookmarkUseCase;
import com.blogs.engagement.bookmarks.application.usecase.ListBookmarksUseCase;
import com.blogs.engagement.bookmarks.application.usecase.RemoveBookmarkUseCase;
import com.blogs.engagement.bookmarks.interfaces.rest.dto.BookmarkResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/bookmarks")
@RequiredArgsConstructor
public class BookmarkController {

    private final AddBookmarkUseCase addBookmarkUseCase;
    private final RemoveBookmarkUseCase removeBookmarkUseCase;
    private final ListBookmarksUseCase listBookmarksUseCase;

    /**
     * UC-20: Lấy danh sách các bài viết đã bookmark của người dùng hiện tại.
     * Sắp xếp theo thời gian lưu mới nhất lên đầu.
     */
    @GetMapping
    @PreAuthorize("hasAuthority('bookmark:write')")
    public ResponseEntity<ApiResponse<List<BookmarkResponse>>> listBookmarks(
            @AuthenticationPrincipal Jwt jwt
    ) {
        UUID userId = UUID.fromString(jwt.getSubject());
        List<BookmarkResponse> items = listBookmarksUseCase.execute(userId).stream()
                .map(BookmarkResponse::from)
                .toList();
        return ResponseEntity.ok(ApiResponse.ok("Bookmarks retrieved", items));
    }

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

    /**
     * UC-19: Bỏ lưu bài viết khỏi danh sách bookmark của người dùng hiện tại.
     * Lấy userId trực tiếp từ JWT subject để đảm bảo chỉ chính chủ mới xóa được bookmark của mình.
     */
    @DeleteMapping("/{postId}")
    @PreAuthorize("hasAuthority('bookmark:write')")
    public ResponseEntity<ApiResponse<Void>> removeBookmark(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID postId
    ) {
        UUID userId = UUID.fromString(jwt.getSubject());
        removeBookmarkUseCase.execute(userId, postId);
        return ResponseEntity.ok(ApiResponse.ok("Bookmark removed", null));
    }
}
