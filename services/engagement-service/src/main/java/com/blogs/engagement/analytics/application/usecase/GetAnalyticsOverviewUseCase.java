package com.blogs.engagement.analytics.application.usecase;

import com.blogs.engagement.analytics.application.port.ViewTrackingPort;
import com.blogs.engagement.analytics.domain.model.AnalyticsOverview;
import com.blogs.engagement.analytics.domain.model.DailyPostView;
import com.blogs.engagement.analytics.domain.model.TopPostView;
import com.blogs.engagement.analytics.domain.repository.PostViewRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * UC-69: Tổng hợp số liệu Analytics Dashboard cho Admin theo kỳ (7d | 30d | 90d | all).
 * Cộng gộp thêm buffer real-time trên Redis của ngày hôm nay để số liệu luôn tức thời.
 */
@Service
@RequiredArgsConstructor
public class GetAnalyticsOverviewUseCase {

    private static final int TOP_POSTS_LIMIT = 5;
    private static final int RECENT_COMMENTS_LIMIT = 5;

    private final PostViewRepository postViewRepository;
    private final ViewTrackingPort viewTrackingPort;

    /**
     * Lấy toàn bộ KPI, chuỗi lượt xem theo ngày (điền 0 cho ngày trống), top 5 bài viết và 5 bình luận mới nhất.
     */
    @Transactional(readOnly = true)
    public AnalyticsOverview execute(String rawRange) {
        String normalizedRange = normalizeRange(rawRange);
        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        LocalDate from = resolveFromDate(normalizedRange, today);

        Map<LocalDate, Long> viewsByDate = new HashMap<>();
        for (DailyPostView item : postViewRepository.findDailyViews(from, today)) {
            viewsByDate.put(item.date(), item.views());
        }

        // Cộng gộp buffer chưa flush của hôm nay trên Redis để Dashboard hiển thị real-time
        Map<UUID, Long> todayBuffer = viewTrackingPort.peekDailyBuffer(today);
        long todayBufferedTotal = todayBuffer.values().stream().mapToLong(Long::longValue).sum();
        if (todayBufferedTotal > 0) {
            viewsByDate.merge(today, todayBufferedTotal, Long::sum);
        }

        List<DailyPostView> filledSeries = buildContinuousSeries(from, today, viewsByDate);
        long totalViews = filledSeries.stream().mapToLong(DailyPostView::views).sum();
        long previousViews = resolvePreviousViews(normalizedRange, from);

        List<TopPostView> topPosts = mergeTopPosts(
                postViewRepository.findTopPosts(from, today, TOP_POSTS_LIMIT * 2),
                todayBuffer
        );

        return new AnalyticsOverview(
                normalizedRange,
                totalViews,
                previousViews,
                postViewRepository.countActiveSubscribers(),
                postViewRepository.countOpenCommentReports(),
                postViewRepository.countVisibleAndHiddenComments(),
                filledSeries,
                topPosts,
                postViewRepository.findRecentComments(RECENT_COMMENTS_LIMIT)
        );
    }

    private long resolvePreviousViews(String range, LocalDate currentFrom) {
        if ("all".equals(range)) {
            return 0L;
        }
        long spanDays = "7d".equals(range) ? 7L : ("90d".equals(range) ? 90L : 30L);
        LocalDate prevTo = currentFrom.minusDays(1);
        LocalDate prevFrom = prevTo.minusDays(spanDays - 1);
        return postViewRepository.findDailyViews(prevFrom, prevTo).stream()
                .mapToLong(DailyPostView::views)
                .sum();
    }

    private static String normalizeRange(String rawRange) {
        if (rawRange == null) {
            return "30d";
        }
        return switch (rawRange.trim().toLowerCase()) {
            case "7d", "30d", "90d", "all" -> rawRange.trim().toLowerCase();
            default -> "30d";
        };
    }

    private static LocalDate resolveFromDate(String range, LocalDate today) {
        return switch (range) {
            case "7d" -> today.minusDays(6);
            case "90d" -> today.minusDays(89);
            case "all" -> today.minusDays(364);
            default -> today.minusDays(29);
        };
    }

    private static List<DailyPostView> buildContinuousSeries(
            LocalDate from,
            LocalDate to,
            Map<LocalDate, Long> viewsByDate
    ) {
        List<DailyPostView> series = new ArrayList<>();
        for (LocalDate d = from; !d.isAfter(to); d = d.plusDays(1)) {
            series.add(new DailyPostView(d, viewsByDate.getOrDefault(d, 0L)));
        }
        return series;
    }

    private static List<TopPostView> mergeTopPosts(
            List<TopPostView> dbTop,
            Map<UUID, Long> todayBuffer
    ) {
        Map<UUID, Long> merged = new HashMap<>();
        for (TopPostView item : dbTop) {
            merged.put(item.postId(), item.views());
        }
        todayBuffer.forEach((postId, views) -> merged.merge(postId, views, Long::sum));
        return merged.entrySet().stream()
                .map(e -> new TopPostView(e.getKey(), e.getValue()))
                .sorted(Comparator.comparingLong(TopPostView::views).reversed())
                .limit(TOP_POSTS_LIMIT)
                .toList();
    }
}
