package com.blogs.blog.posts.interfaces.rest;

import com.blogs.blog.posts.application.command.CreatePostCommand;
import com.blogs.blog.posts.application.command.SchedulePostCommand;
import com.blogs.blog.posts.application.command.UpdatePostCommand;
import com.blogs.blog.posts.application.query.PostDetailResult;
import com.blogs.blog.posts.application.query.PostRevisionResult;
import com.blogs.blog.posts.application.query.PostSummaryResult;
import com.blogs.blog.posts.application.usecase.*;
import com.blogs.blog.posts.domain.model.PostStatus;
import com.blogs.blog.posts.interfaces.rest.dto.CreatePostRequest;
import com.blogs.blog.posts.interfaces.rest.dto.SchedulePostRequest;
import com.blogs.blog.posts.interfaces.rest.dto.UpdatePostRequest;
import com.blogs.common.web.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST Controller quản lý bài viết & lịch sử chỉnh sửa cho Admin (UC-30 -> UC-41).
 * Tất cả endpoint đều yêu cầu permission 'post:write'.
 */
@RestController
@RequestMapping("/api/v1/admin/posts")
@PreAuthorize("hasAuthority('post:write')")
@RequiredArgsConstructor
public class AdminPostController {

    private final ListAdminPostsUseCase listAdminPostsUseCase;
    private final CreatePostUseCase createPostUseCase;
    private final UpdatePostUseCase updatePostUseCase;
    private final GetAdminPostUseCase getAdminPostUseCase;
    private final PublishPostUseCase publishPostUseCase;
    private final SchedulePostUseCase schedulePostUseCase;
    private final UnpublishPostUseCase unpublishPostUseCase;
    private final TrashPostUseCase trashPostUseCase;
    private final RestorePostUseCase restorePostUseCase;
    private final HardDeletePostUseCase hardDeletePostUseCase;
    private final PostRevisionUseCase postRevisionUseCase;

    @GetMapping
    public ResponseEntity<ApiResponse<List<PostSummaryResult>>> listPosts(
            @RequestParam(required = false) PostStatus status,
            @RequestParam(required = false) UUID tagId,
            @RequestParam(name = "q", required = false, defaultValue = "") String query,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int limit
    ) {
        return ResponseEntity.ok(ApiResponse.ok(listAdminPostsUseCase.execute(status, tagId, query, page, limit)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<PostDetailResult>> createPost(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody CreatePostRequest request
    ) {
        UUID authorId = UUID.fromString(jwt.getSubject());
        PostDetailResult created = createPostUseCase.execute(new CreatePostCommand(
                authorId,
                request.title(),
                request.slug(),
                request.excerpt(),
                request.contentMarkdown(),
                request.contentHtml(),
                request.coverImageUrl(),
                request.featured(),
                request.metaTitle(),
                request.metaDescription(),
                request.ogImageUrl(),
                request.tagIds()
        ));
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.created("Post created successfully", created));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PostDetailResult>> getPost(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(getAdminPostUseCase.execute(id)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<PostDetailResult>> updatePost(
            @PathVariable UUID id,
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody UpdatePostRequest request
    ) {
        UUID editorId = UUID.fromString(jwt.getSubject());
        PostDetailResult updated = updatePostUseCase.execute(new UpdatePostCommand(
                id,
                editorId,
                request.title(),
                request.slug(),
                request.excerpt(),
                request.contentMarkdown(),
                request.contentHtml(),
                request.coverImageUrl(),
                request.featured(),
                request.metaTitle(),
                request.metaDescription(),
                request.ogImageUrl(),
                request.tagIds()
        ));
        return ResponseEntity.ok(ApiResponse.ok(updated));
    }

    @PostMapping("/{id}/publish")
    public ResponseEntity<ApiResponse<PostDetailResult>> publishPost(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(publishPostUseCase.execute(id)));
    }

    @PostMapping("/{id}/schedule")
    public ResponseEntity<ApiResponse<PostDetailResult>> schedulePost(
            @PathVariable UUID id,
            @Valid @RequestBody SchedulePostRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.ok(
                schedulePostUseCase.execute(new SchedulePostCommand(id, request.scheduledAt()))
        ));
    }

    @PostMapping("/{id}/unpublish")
    public ResponseEntity<ApiResponse<PostDetailResult>> unpublishPost(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(unpublishPostUseCase.execute(id)));
    }

    @PostMapping("/{id}/trash")
    public ResponseEntity<ApiResponse<PostDetailResult>> trashPost(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(trashPostUseCase.execute(id)));
    }

    @PostMapping("/{id}/restore")
    public ResponseEntity<ApiResponse<PostDetailResult>> restorePost(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(restorePostUseCase.execute(id)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> hardDeletePost(@PathVariable UUID id) {
        hardDeletePostUseCase.execute(id);
        return ResponseEntity.ok(ApiResponse.okMessage("Post permanently deleted"));
    }

    @GetMapping("/{id}/revisions")
    public ResponseEntity<ApiResponse<List<PostRevisionResult>>> listRevisions(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(postRevisionUseCase.listRevisions(id)));
    }

    @GetMapping("/{id}/revisions/{revId}")
    public ResponseEntity<ApiResponse<PostRevisionResult>> getRevision(
            @PathVariable UUID id,
            @PathVariable UUID revId
    ) {
        return ResponseEntity.ok(ApiResponse.ok(postRevisionUseCase.getRevision(id, revId)));
    }

    @PostMapping("/{id}/revisions/{revId}/restore")
    public ResponseEntity<ApiResponse<PostDetailResult>> restoreRevision(
            @PathVariable UUID id,
            @PathVariable UUID revId,
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(defaultValue = "") String renderedHtml
    ) {
        UUID editorId = UUID.fromString(jwt.getSubject());
        return ResponseEntity.ok(ApiResponse.ok(postRevisionUseCase.restoreRevision(id, revId, editorId, renderedHtml)));
    }
}
