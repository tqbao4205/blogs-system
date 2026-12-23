package com.blogs.blog.interfaces.rest;

import com.blogs.blog.application.dto.tag.TagResult;
import com.blogs.blog.application.service.TagApplicationService;
import com.blogs.blog.interfaces.rest.dto.tag.CreateTagRequest;
import com.blogs.blog.interfaces.rest.dto.tag.UpdateTagRequest;
import com.blogs.common.web.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST Controller quản lý Tags cho Admin (UC-48 -> UC-51).
 * Tất cả endpoint đều yêu cầu quyền 'tag:write'.
 */
@RestController
@RequestMapping("/api/v1/admin/tags")
@PreAuthorize("hasAuthority('tag:write')")
@RequiredArgsConstructor
public class AdminTagController {

    private final TagApplicationService tagApplicationService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<TagResult>>> listTags(
            @RequestParam(name = "q", required = false, defaultValue = "") String query,
            @RequestParam(name = "sort", required = false, defaultValue = "name_asc") String sort,
            @RequestParam(name = "page", required = false, defaultValue = "1") int page,
            @RequestParam(name = "limit", required = false, defaultValue = "50") int limit
    ) {
        List<TagResult> tags = tagApplicationService.listTagsForAdmin(query, sort, page, limit);
        return ResponseEntity.ok(ApiResponse.ok(tags));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<TagResult>> createTag(@Valid @RequestBody CreateTagRequest request) {
        TagResult created = tagApplicationService.createTag(
                request.name(),
                request.slug(),
                request.description()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.created("Tag created successfully", created));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<TagResult>> updateTag(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateTagRequest request
    ) {
        TagResult updated = tagApplicationService.updateTag(
                id,
                request.name(),
                request.slug(),
                request.description()
        );
        return ResponseEntity.ok(ApiResponse.ok(updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteTag(@PathVariable UUID id) {
        tagApplicationService.deleteTag(id);
        return ResponseEntity.ok(ApiResponse.okMessage("Tag deleted successfully"));
    }
}
