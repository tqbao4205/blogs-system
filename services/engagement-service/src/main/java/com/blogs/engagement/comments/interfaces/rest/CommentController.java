package com.blogs.engagement.comments.interfaces.rest;

import com.blogs.common.web.ApiResponse;
import com.blogs.engagement.comments.application.query.CommentReportResult;
import com.blogs.engagement.comments.application.query.CommentResult;
import com.blogs.engagement.comments.application.port.AuthorProfilePort;
import com.blogs.engagement.comments.application.usecase.CreateCommentUseCase;
import com.blogs.engagement.comments.application.usecase.DeleteCommentUseCase;
import com.blogs.engagement.comments.application.usecase.ListPostCommentsUseCase;
import com.blogs.engagement.comments.application.usecase.ReportCommentUseCase;
import com.blogs.engagement.comments.application.usecase.UpdateCommentUseCase;
import com.blogs.engagement.comments.domain.repository.CommentReportRepository;
import com.blogs.engagement.comments.interfaces.rest.dto.CommentReportResponse;
import com.blogs.engagement.comments.interfaces.rest.dto.CommentResponse;
import com.blogs.engagement.comments.interfaces.rest.dto.CreateCommentRequest;
import com.blogs.engagement.comments.interfaces.rest.dto.ReportCommentRequest;
import com.blogs.engagement.comments.interfaces.rest.dto.UpdateCommentRequest;
import jakarta.validation.Valid;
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
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/**
 * REST Controller cung cấp các API bình luận dành cho độc giả.
 */
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class CommentController {

    /** Use case UC-21: lấy danh sách bình luận 2 cấp. */
    private final ListPostCommentsUseCase listPostCommentsUseCase;
    /** Use case UC-22: tạo bình luận mới / reply cấp 2 và phát realtime qua WebSocket. */
    private final CreateCommentUseCase createCommentUseCase;
    /** Use case UC-23: chỉnh sửa bình luận chính chủ và phát realtime qua WebSocket. */
    private final UpdateCommentUseCase updateCommentUseCase;
    /** Use case UC-24: xóa mềm bình luận chính chủ và phát realtime qua WebSocket. */
    private final DeleteCommentUseCase deleteCommentUseCase;
    /** Use case UC-25: báo cáo bình luận vi phạm. */
    private final ReportCommentUseCase reportCommentUseCase;
    /** Port lấy tên và avatar người bình luận từ identity-service (có cache Redis). */
    private final AuthorProfilePort authorProfilePort;
    /** Repository lấy danh sách bình luận người dùng hiện tại đã báo cáo. */
    private final CommentReportRepository commentReportRepository;

    /**
     * UC-21: Lấy danh sách bình luận 2 cấp đang hiển thị công khai của một bài viết.
     */
    @GetMapping("/posts/{postId}/comments")
    public ResponseEntity<ApiResponse<List<CommentResponse>>> listPostComments(@PathVariable UUID postId) {
        List<CommentResult> tree = listPostCommentsUseCase.execute(postId);
        // Gom toàn bộ authorId (cả gốc lẫn reply) để batch lookup 1 lần duy nhất
        var authorIds = tree.stream()
                .flatMap(root -> java.util.stream.Stream.concat(
                        java.util.stream.Stream.of(root.authorId()),
                        root.replies().stream().map(CommentResult::authorId)
                ))
                .distinct()
                .toList();
        var profiles = authorProfilePort.getByIds(authorIds);

        List<CommentResponse> items = tree.stream()
                .map(root -> {
                    var rp = profiles.get(root.authorId());
                    List<CommentResponse> replies = root.replies().stream()
                            .map(reply -> {
                                var rpp = profiles.get(reply.authorId());
                                return CommentResponse.from(
                                        reply,
                                        rpp != null ? rpp.displayName() : null,
                                        rpp != null ? rpp.avatarUrl() : null
                                );
                            })
                            .toList();
                    return new CommentResponse(
                            root.id(),
                            root.postId(),
                            root.authorId(),
                            rp != null ? rp.displayName() : null,
                            rp != null ? rp.avatarUrl() : null,
                            root.parentId(),
                            root.content(),
                            root.status(),
                            root.createdAt(),
                            root.updatedAt(),
                            replies
                    );
                })
                .toList();
        return ResponseEntity.ok(ApiResponse.ok("Comments retrieved", items));
    }

    /**
     * UC-22: Tạo bình luận mới (cấp 1) hoặc reply cấp 2.
     * Lấy authorId trực tiếp từ JWT subject để chống giả mạo người viết.
     */
    @PostMapping("/comments")
    @PreAuthorize("hasAuthority('comment:write')")
    public ResponseEntity<ApiResponse<CommentResponse>> createComment(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody CreateCommentRequest request
    ) {
        UUID authorId = UUID.fromString(jwt.getSubject());
        CommentResult result = createCommentUseCase.execute(
                request.postId(),
                authorId,
                request.parentId(),
                request.content()
        );
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Comment created", CommentResponse.from(result)));
    }

    /**
     * UC-23: Chỉnh sửa nội dung bình luận chính chủ.
     */
    @PutMapping("/comments/{id}")
    @PreAuthorize("hasAuthority('comment:write')")
    public ResponseEntity<ApiResponse<CommentResponse>> updateComment(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID id,
            @Valid @RequestBody UpdateCommentRequest request
    ) {
        UUID userId = UUID.fromString(jwt.getSubject());
        CommentResult result = updateCommentUseCase.execute(id, userId, request.content());
        return ResponseEntity.ok(ApiResponse.ok("Comment updated", CommentResponse.from(result)));
    }

    /**
     * UC-24: Xóa mềm bình luận chính chủ.
     */
    @DeleteMapping("/comments/{id}")
    @PreAuthorize("hasAuthority('comment:write')")
    public ResponseEntity<ApiResponse<Void>> deleteComment(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID id
    ) {
        UUID userId = UUID.fromString(jwt.getSubject());
        deleteCommentUseCase.execute(id, userId);
        return ResponseEntity.ok(ApiResponse.ok("Comment deleted", null));
    }

    /**
     * Lấy danh sách commentId mà người dùng hiện tại đã từng báo cáo (để giữ trạng thái Reported khi reload).
     */
    @GetMapping("/comments/my-reports")
    public ResponseEntity<ApiResponse<List<UUID>>> listMyReportedComments(@AuthenticationPrincipal Jwt jwt) {
        UUID reporterId = UUID.fromString(jwt.getSubject());
        return ResponseEntity.ok(ApiResponse.ok("Reported comments retrieved",
                commentReportRepository.findReportedCommentIdsByReporterId(reporterId)));
    }

    /**
     * UC-25: Báo cáo bình luận vi phạm gửi Admin kiểm duyệt.
     */
    @PostMapping("/comments/{id}/report")
    @PreAuthorize("hasAuthority('comment:report')")
    public ResponseEntity<ApiResponse<CommentReportResponse>> reportComment(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID id,
            @Valid @RequestBody ReportCommentRequest request
    ) {
        UUID reporterId = UUID.fromString(jwt.getSubject());
        CommentReportResult result = reportCommentUseCase.execute(id, reporterId, request.reason());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Comment reported", CommentReportResponse.from(result)));
    }
}
