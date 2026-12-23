package com.blogs.blog.tags.interfaces.rest;

import com.blogs.blog.tags.application.query.TagResult;
import com.blogs.blog.tags.application.usecase.GetPublicTagsUseCase;
import com.blogs.common.web.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST Controller công khai cho độc giả xem danh sách & chi tiết Tags.
 */
@RestController
@RequestMapping("/api/v1/tags")
@RequiredArgsConstructor
public class PublicTagController {

    private final GetPublicTagsUseCase getPublicTagsUseCase;

    @GetMapping
    public ResponseEntity<ApiResponse<List<TagResult>>> listPublicTags() {
        return ResponseEntity.ok(ApiResponse.ok(getPublicTagsUseCase.listAll()));
    }

    @GetMapping("/{slug}")
    public ResponseEntity<ApiResponse<TagResult>> getPublicTagBySlug(@PathVariable String slug) {
        return ResponseEntity.ok(ApiResponse.ok(getPublicTagsUseCase.getBySlug(slug)));
    }
}
