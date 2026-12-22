package com.blogs.identity.interfaces.rest;

import com.blogs.common.web.ApiResponse;
import com.blogs.identity.application.query.PublicAuthorResult;
import com.blogs.identity.application.usecase.ProfileUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/authors")
@RequiredArgsConstructor
public class AuthorController {

    private final ProfileUseCase profileUseCase;

    @GetMapping("/{slug}")
    public ResponseEntity<ApiResponse<PublicAuthorResult>> getAuthor(@PathVariable String slug) {
        return ResponseEntity.ok(ApiResponse.ok(profileUseCase.getAuthorBySlug(slug)));
    }
}
