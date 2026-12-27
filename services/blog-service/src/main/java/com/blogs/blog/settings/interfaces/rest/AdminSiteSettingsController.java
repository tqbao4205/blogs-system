package com.blogs.blog.settings.interfaces.rest;

import com.blogs.blog.settings.application.usecase.UpdateNavigationUseCase;
import com.blogs.blog.settings.application.usecase.UpdateSiteSettingsUseCase;
import com.blogs.blog.settings.domain.model.SiteSettings;
import com.blogs.blog.settings.interfaces.rest.dto.SiteSettingsResponse;
import com.blogs.blog.settings.interfaces.rest.dto.UpdateNavigationRequest;
import com.blogs.blog.settings.interfaces.rest.dto.UpdateSiteSettingsRequest;
import com.blogs.common.web.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST Controller quản trị cấu hình site (UC-55, UC-56).
 */
@RestController
@RequestMapping("/api/v1/admin/settings")
@RequiredArgsConstructor
public class AdminSiteSettingsController {

    private final UpdateSiteSettingsUseCase updateSiteSettingsUseCase;
    private final UpdateNavigationUseCase updateNavigationUseCase;

    @PutMapping
    @PreAuthorize("hasAuthority('settings:write')")
    public ResponseEntity<ApiResponse<SiteSettingsResponse>> updateGeneral(
            @Valid @RequestBody UpdateSiteSettingsRequest request
    ) {
        SiteSettings updated = updateSiteSettingsUseCase.execute(
                request.siteTitle(),
                request.siteDescription(),
                request.logoUrl(),
                request.coverImageUrl(),
                request.accentColor(),
                request.timezone(),
                request.footerText(),
                request.commentsEnabled()
        );
        return ResponseEntity.ok(ApiResponse.ok("Site settings updated", SiteSettingsResponse.from(updated)));
    }

    @PutMapping("/navigation")
    @PreAuthorize("hasAuthority('settings:write')")
    public ResponseEntity<ApiResponse<SiteSettingsResponse>> updateNavigation(
            @Valid @RequestBody UpdateNavigationRequest request
    ) {
        SiteSettings updated = updateNavigationUseCase.execute(
                request.primaryNavigation(),
                request.secondaryNavigation()
        );
        return ResponseEntity.ok(ApiResponse.ok("Navigation updated", SiteSettingsResponse.from(updated)));
    }
}
