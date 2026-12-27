package com.blogs.engagement.analytics.interfaces.rest.dto;

import com.blogs.engagement.analytics.domain.model.AnalyticsOverview;
import com.blogs.engagement.analytics.domain.model.DailyPostView;
import com.blogs.engagement.analytics.domain.model.RecentCommentSummary;
import com.blogs.engagement.analytics.domain.model.TopPostView;

import java.util.List;

/**
 * Response DTO cho API Admin Analytics Dashboard (UC-69).
 */
public record AnalyticsOverviewResponse(
        String range,
        long totalViews,
        long previousViews,
        long activeSubscribers,
        long openReports,
        long totalComments,
        List<DailyPostView> dailyViews,
        List<TopPostView> topPosts,
        List<RecentCommentSummary> recentComments
) {
    public static AnalyticsOverviewResponse from(AnalyticsOverview overview) {
        return new AnalyticsOverviewResponse(
                overview.range(),
                overview.totalViews(),
                overview.previousViews(),
                overview.activeSubscribers(),
                overview.openReports(),
                overview.totalComments(),
                overview.dailyViews(),
                overview.topPosts(),
                overview.recentComments()
        );
    }
}
