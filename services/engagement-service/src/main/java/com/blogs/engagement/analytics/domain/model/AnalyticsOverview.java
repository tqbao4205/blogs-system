package com.blogs.engagement.analytics.domain.model;

import java.util.List;

/**
 * Tổng quan dữ liệu Analytics trong kỳ (UC-69).
 */
public record AnalyticsOverview(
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
}
