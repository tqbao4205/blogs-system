package com.blogs.engagement.analytics.application.usecase;

import com.blogs.engagement.analytics.application.port.ViewTrackingPort;
import com.blogs.engagement.analytics.domain.model.AnalyticsOverview;
import com.blogs.engagement.analytics.domain.model.DailyPostView;
import com.blogs.engagement.analytics.domain.model.RecentCommentSummary;
import com.blogs.engagement.analytics.domain.model.TopPostView;
import com.blogs.engagement.analytics.domain.repository.PostViewRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AnalyticsUseCasesTest {

    @Mock private ViewTrackingPort viewTrackingPort;
    @Mock private PostViewRepository postViewRepository;

    @Test
    void trackPostView_ignoresBotsAndNullAndHandlesDedupAndRedisFailure() {
        TrackPostViewUseCase useCase = new TrackPostViewUseCase(viewTrackingPort);
        UUID postId = UUID.randomUUID();

        // Bot / blank UA / null postId bị bỏ qua
        useCase.execute(null, "Mozilla/5.0", "1.2.3.4");
        useCase.execute(postId, "", "1.2.3.4");
        useCase.execute(postId, "Googlebot/2.1", "1.2.3.4");
        verify(viewTrackingPort, never()).tryAcquireDedup(any(), anyString(), any());

        // Lượt xem mới hợp lệ -> tăng buffer
        when(viewTrackingPort.tryAcquireDedup(eq(postId), anyString(), eq(Duration.ofMinutes(30)))).thenReturn(true);
        useCase.execute(postId, "Mozilla/5.0", "1.2.3.4");
        verify(viewTrackingPort).incrementDailyBuffer(any(LocalDate.class), eq(postId));

        // Trùng trong 30 phút -> không tăng buffer
        when(viewTrackingPort.tryAcquireDedup(eq(postId), anyString(), eq(Duration.ofMinutes(30)))).thenReturn(false);
        useCase.execute(postId, "Mozilla/5.0", "1.2.3.4");

        // Redis lỗi -> fail-open không ném exception
        when(viewTrackingPort.tryAcquireDedup(eq(postId), anyString(), any())).thenThrow(new RuntimeException("Redis down"));
        useCase.execute(postId, "Mozilla/5.0", null);
    }

    @Test
    void flushPostViews_drainsYesterdayAndTodayAndUpserts() {
        FlushPostViewsUseCase useCase = new FlushPostViewsUseCase(viewTrackingPort, postViewRepository);
        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        LocalDate yesterday = today.minusDays(1);
        UUID p1 = UUID.randomUUID();

        when(viewTrackingPort.drainDailyBuffer(yesterday)).thenReturn(Map.of());
        when(viewTrackingPort.drainDailyBuffer(today)).thenReturn(Map.of(p1, 4L));

        int total = useCase.execute();

        assertThat(total).isEqualTo(4);
        verify(postViewRepository, never()).batchUpsertDailyViews(eq(yesterday), any());
        verify(postViewRepository).batchUpsertDailyViews(today, Map.of(p1, 4L));
    }

    @Test
    void getAnalyticsOverview_fillsGapDaysAndMergesTodayBuffer() {
        GetAnalyticsOverviewUseCase useCase = new GetAnalyticsOverviewUseCase(postViewRepository, viewTrackingPort);
        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        UUID p1 = UUID.randomUUID();
        UUID p2 = UUID.randomUUID();

        when(postViewRepository.findDailyViews(today.minusDays(6), today))
                .thenReturn(List.of(new DailyPostView(today.minusDays(2), 10L)));
        when(viewTrackingPort.peekDailyBuffer(today)).thenReturn(Map.of(p1, 3L, p2, 2L));
        when(postViewRepository.findTopPosts(today.minusDays(6), today, 10))
                .thenReturn(List.of(new TopPostView(p1, 7L)));
        when(postViewRepository.countActiveSubscribers()).thenReturn(12L);
        when(postViewRepository.countOpenCommentReports()).thenReturn(1L);
        when(postViewRepository.countVisibleAndHiddenComments()).thenReturn(20L);
        when(postViewRepository.findRecentComments(5)).thenReturn(List.of(
                new RecentCommentSummary(UUID.randomUUID(), p1, UUID.randomUUID(), "Alice", "Great!", "VISIBLE", Instant.now())
        ));

        AnalyticsOverview overview = useCase.execute("7d");

        assertThat(overview.range()).isEqualTo("7d");
        assertThat(overview.dailyViews()).hasSize(7);
        assertThat(overview.totalViews()).isEqualTo(15L); // 10 + (3 + 2)
        assertThat(overview.topPosts().get(0).postId()).isEqualTo(p1);
        assertThat(overview.topPosts().get(0).views()).isEqualTo(10L); // 7 + 3
        assertThat(overview.activeSubscribers()).isEqualTo(12L);
        assertThat(overview.openReports()).isEqualTo(1L);
        assertThat(overview.recentComments()).hasSize(1);

        // Kiểm tra các nhánh range mặc định & 90d & all
        assertThat(useCase.execute(null).range()).isEqualTo("30d");
        assertThat(useCase.execute("90d").dailyViews()).hasSize(90);
        assertThat(useCase.execute("all").dailyViews()).hasSize(365);
        assertThat(useCase.execute("invalid").range()).isEqualTo("30d");
    }
}
