package com.blogs.blog.tags.interfaces.rest;

import com.blogs.blog.tags.application.command.CreateTagCommand;
import com.blogs.blog.tags.application.command.UpdateTagCommand;
import com.blogs.blog.tags.application.query.TagResult;
import com.blogs.blog.tags.application.usecase.CreateTagUseCase;
import com.blogs.blog.tags.application.usecase.DeleteTagUseCase;
import com.blogs.blog.tags.application.usecase.ListAdminTagsUseCase;
import com.blogs.blog.tags.application.usecase.UpdateTagUseCase;
import com.blogs.blog.tags.interfaces.rest.dto.CreateTagRequest;
import com.blogs.blog.tags.interfaces.rest.dto.UpdateTagRequest;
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

    private final ListAdminTagsUseCase listAdminTagsUseCase;
    private final CreateTagUseCase createTagUseCase;
    private final UpdateTagUseCase updateTagUseCase;
    private final DeleteTagUseCase deleteTagUseCase;

    @GetMapping
    public ResponseEntity<ApiResponse<List<TagResult>>> listTags(
            @RequestParam(name = "q", required = false, defaultValue = "") String query,
            @RequestParam(name = "sort", required = false, defaultValue = "name_asc") String sort,
            @RequestParam(name = "page", required = false, defaultValue = "1") int page,
            @RequestParam(name = "limit", required = false, defaultValue = "50") int limit
    ) {
        List<TagResult> tags = listAdminTagsUseCase.execute(query, sort, page, limit);
        return ResponseEntity.ok(ApiResponse.ok(tags));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<TagResult>> createTag(@Valid @RequestBody CreateTagRequest request) {
        TagResult created = createTagUseCase.execute(new CreateTagCommand(
                request.name(),
                request.slug(),
                request.description()
        ));
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.created("Tag created successfully", created));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<TagResult>> updateTag(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateTagRequest request
    ) {
        TagResult updated = updateTagUseCase.execute(new UpdateTagCommand(
                id,
                request.name(),
                request.slug(),
                request.description()
        ));
        return ResponseEntity.ok(ApiResponse.ok(updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteTag(@PathVariable UUID id) {
        deleteTagUseCase.execute(id);
        return ResponseEntity.ok(ApiResponse.okMessage("Tag deleted successfully"));
    }
}
