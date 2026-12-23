package com.blogs.blog.media.interfaces.rest;

import com.blogs.blog.media.application.query.MediaAssetResult;
import com.blogs.blog.media.application.usecase.DeleteMediaUseCase;
import com.blogs.blog.media.application.usecase.ListMediaUseCase;
import com.blogs.blog.media.application.usecase.UploadMediaUseCase;
import com.blogs.common.web.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

/**
 * REST Controller quản lý Media Library cho Admin (UC-52 -> UC-54).
 * Tất cả endpoint đều yêu cầu permission 'media:write'.
 */
@RestController
@RequestMapping("/api/v1/admin/media")
@PreAuthorize("hasAuthority('media:write')")
@RequiredArgsConstructor
public class AdminMediaController {

    private final UploadMediaUseCase uploadMediaUseCase;
    private final ListMediaUseCase listMediaUseCase;
    private final DeleteMediaUseCase deleteMediaUseCase;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<MediaAssetResult>> upload(
            @AuthenticationPrincipal Jwt jwt,
            @RequestPart("file") MultipartFile file,
            @RequestPart(value = "altText", required = false) String altText,
            @RequestPart(value = "postId", required = false) String postId
    ) throws IOException {
        UUID uploaderId = UUID.fromString(jwt.getSubject());
        UUID parsedPostId = (postId == null || postId.isBlank()) ? null : UUID.fromString(postId.trim());
        MediaAssetResult result = uploadMediaUseCase.execute(
                uploaderId,
                parsedPostId,
                file.getOriginalFilename(),
                file.getContentType(),
                file.getBytes(),
                altText
        );
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Media uploaded successfully", result));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<MediaAssetResult>>> list(
            @RequestParam(name = "q", required = false, defaultValue = "") String query,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "24") int limit
    ) {
        return ResponseEntity.ok(ApiResponse.ok(listMediaUseCase.execute(query, page, limit)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable UUID id) {
        deleteMediaUseCase.execute(id);
        return ResponseEntity.ok(ApiResponse.okMessage("Media deleted successfully"));
    }
}
