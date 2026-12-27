package com.blogs.blog.settings.interfaces.rest;

import com.blogs.blog.settings.application.usecase.GetSiteSettingsUseCase;
import com.blogs.blog.settings.interfaces.rest.dto.SiteSettingsResponse;
import com.blogs.common.web.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST Controller công khai trả cấu hình thương hiệu & menu điều hướng cho Public Blog.
 */
@RestController
@RequestMapping("/api/v1/settings")
@RequiredArgsConstructor
public class SiteSettingsController {

    private final GetSiteSettingsUseCase getSiteSettingsUseCase;

    @GetMapping
    public ResponseEntity<ApiResponse<SiteSettingsResponse>> getPublicSettings() {
        return ResponseEntity.ok(
                ApiResponse.ok("Site settings retrieved", SiteSettingsResponse.from(getSiteSettingsUseCase.execute()))
        );
    }
}
