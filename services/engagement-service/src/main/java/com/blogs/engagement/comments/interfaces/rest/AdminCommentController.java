package com.blogs.engagement.comments.interfaces.rest;

import com.blogs.common.web.ApiResponse;
import com.blogs.engagement.comments.application.port.AuthorProfilePort;
import com.blogs.engagement.comments.application.query.CommentResult;
import com.blogs.engagement.comments.application.usecase.AdminDeleteCommentUseCase;
import com.blogs.engagement.comments.application.usecase.HideCommentUseCase;
import com.blogs.engagement.comments.application.usecase.ListAdminCommentsUseCase;
import com.blogs.engagement.comments.application.usecase.UnhideCommentUseCase;
import com.blogs.engagement.comments.domain.model.CommentStatus;
import com.blogs.engagement.comments.interfaces.rest.dto.CommentResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/**
 * REST Controller cung cấp các API kiểm duyệt bình luận dành cho Admin (UC-57 -> UC-62).
 */
@RestController
@RequestMapping("/api/v1/admin/comments")
@RequiredArgsConstructor
public class AdminCommentController {

    /** Use case UC-57: xem danh sách bình luận (có lọc theo status). */
    private final ListAdminCommentsUseCase listAdminCommentsUseCase;
    /** Use case UC-58: ẩn bình luận. */
    private final HideCommentUseCase hideCommentUseCase;
    /** Use case UC-59: hiện lại bình luận. */
    private final UnhideCommentUseCase unhideCommentUseCase;
    /** Use case UC-60: Admin xóa mềm bình luận. */
    private final AdminDeleteCommentUseCase adminDeleteCommentUseCase;
    /** Port lấy tên và avatar người bình luận từ identity-service (có cache Redis). */
    private final AuthorProfilePort authorProfilePort;

    /**
     * UC-57: Lấy danh sách tất cả bình luận trong hệ thống, sắp xếp mới nhất trước.
     */
    @GetMapping
    @PreAuthorize("hasAuthority('comment:moderate')")
    public ResponseEntity<ApiResponse<List<CommentResponse>>> listComments(
            @RequestParam(required = false) CommentStatus status
    ) {
        List<CommentResult> list = listAdminCommentsUseCase.execute(status);
        var authorIds = list.stream().map(CommentResult::authorId).distinct().toList();
        var profiles = authorProfilePort.getByIds(authorIds);

        List<CommentResponse> items = list.stream()
                .map(c -> {
                    var p = profiles.get(c.authorId());
                    return CommentResponse.from(
                            c,
                            p != null ? p.displayName() : null,
                            p != null ? p.avatarUrl() : null
                    );
                })
                .toList();
        return ResponseEntity.ok(ApiResponse.ok("Admin comments retrieved", items));
    }

    /** UC-58: Admin ẩn một bình luận. */
    @PostMapping("/{id}/hide")
    @PreAuthorize("hasAuthority('comment:moderate')")
    public ResponseEntity<ApiResponse<CommentResponse>> hideComment(@PathVariable UUID id) {
        CommentResult result = hideCommentUseCase.execute(id);
        return ResponseEntity.ok(ApiResponse.ok("Comment hidden", CommentResponse.from(result)));
    }

    /** UC-59: Admin hiện lại một bình luận đã ẩn. */
    @PostMapping("/{id}/unhide")
    @PreAuthorize("hasAuthority('comment:moderate')")
    public ResponseEntity<ApiResponse<CommentResponse>> unhideComment(@PathVariable UUID id) {
        CommentResult result = unhideCommentUseCase.execute(id);
        return ResponseEntity.ok(ApiResponse.ok("Comment unhidden", CommentResponse.from(result)));
    }

    /** UC-60: Admin xóa mềm một bình luận. */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('comment:moderate')")
    public ResponseEntity<ApiResponse<Void>> deleteComment(@PathVariable UUID id) {
        adminDeleteCommentUseCase.execute(id);
        return ResponseEntity.ok(ApiResponse.ok("Comment deleted", null));
    }
}
