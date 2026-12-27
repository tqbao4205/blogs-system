package com.blogs.engagement.analytics.interfaces.rest;

import com.blogs.common.web.ApiResponse;
import com.blogs.engagement.analytics.application.usecase.GetAnalyticsOverviewUseCase;
import com.blogs.engagement.analytics.interfaces.rest.dto.AnalyticsOverviewResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST Controller quản trị Analytics Dashboard dành cho Admin (UC-69).
 */
@RestController
@RequestMapping("/api/v1/admin/analytics")
@RequiredArgsConstructor
public class AdminAnalyticsController {

    private final GetAnalyticsOverviewUseCase getAnalyticsOverviewUseCase;

    /**
     * UC-69: Lấy tổng quan KPI, lượt xem theo ngày, top 5 bài viết và 5 bình luận mới nhất.
     */
    @GetMapping
    @PreAuthorize("hasAuthority('analytics:read')")
    public ResponseEntity<ApiResponse<AnalyticsOverviewResponse>> getOverview(
            @RequestParam(defaultValue = "30d") String range
    ) {
        AnalyticsOverviewResponse data = AnalyticsOverviewResponse.from(
                getAnalyticsOverviewUseCase.execute(range)
        );
        return ResponseEntity.ok(ApiResponse.ok("Analytics overview retrieved", data));
    }
}
