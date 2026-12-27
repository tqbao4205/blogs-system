package com.blogs.engagement.analytics.infrastructure;

import com.blogs.common.web.ApiResponse;
import com.blogs.engagement.analytics.application.usecase.FlushPostViewsUseCase;
import com.blogs.engagement.analytics.application.usecase.GetAnalyticsOverviewUseCase;
import com.blogs.engagement.analytics.application.usecase.TrackPostViewUseCase;
import com.blogs.engagement.analytics.domain.model.AnalyticsOverview;
import com.blogs.engagement.analytics.infrastructure.persistence.JdbcPostViewRepositoryAdapter;
import com.blogs.engagement.analytics.infrastructure.redis.RedisViewTrackingAdapter;
import com.blogs.engagement.analytics.infrastructure.scheduler.PostViewFlushScheduler;
import com.blogs.engagement.analytics.interfaces.rest.AdminAnalyticsController;
import com.blogs.engagement.analytics.interfaces.rest.AnalyticsController;
import com.blogs.engagement.analytics.interfaces.rest.dto.AnalyticsOverviewResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import java.sql.Date;
import java.time.Duration;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AnalyticsInfraAndControllerTest {

    @Mock private StringRedisTemplate redisTemplate;
    @Mock private ValueOperations<String, String> valueOperations;
    @Mock private HashOperations<String, Object, Object> hashOperations;
    @Mock private JdbcTemplate jdbcTemplate;
    @Mock private TrackPostViewUseCase trackPostViewUseCase;
    @Mock private FlushPostViewsUseCase flushPostViewsUseCase;
    @Mock private GetAnalyticsOverviewUseCase getAnalyticsOverviewUseCase;
    @Mock private HttpServletRequest httpRequest;

    @Test
    void redisViewTrackingAdapter_dedupIncrementDrainAndPeek() {
        RedisViewTrackingAdapter adapter = new RedisViewTrackingAdapter(redisTemplate);
        UUID postId = UUID.randomUUID();
        LocalDate date = LocalDate.of(2026, 12, 27);

        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.setIfAbsent("view:dedup:" + postId + ":h1", "1", Duration.ofMinutes(30)))
                .thenReturn(true);
        assertThat(adapter.tryAcquireDedup(postId, "h1", Duration.ofMinutes(30))).isTrue();

        when(redisTemplate.opsForHash()).thenReturn(hashOperations);
        adapter.incrementDailyBuffer(date, postId);
        verify(hashOperations).increment("view:buffer:2026-12-27", postId.toString(), 1L);

        when(redisTemplate.hasKey("view:buffer:2026-12-27")).thenReturn(false);
        assertThat(adapter.drainDailyBuffer(date)).isEmpty();

        when(redisTemplate.hasKey("view:buffer:2026-12-27")).thenReturn(true);
        when(hashOperations.entries(anyString())).thenReturn(Map.of(postId.toString(), "5", "bad-uuid", "1"));
        Map<UUID, Long> drained = adapter.drainDailyBuffer(date);
        assertThat(drained).containsEntry(postId, 5L);

        when(hashOperations.entries("view:buffer:2026-12-27")).thenReturn(Map.of(postId.toString(), "2"));
        assertThat(adapter.peekDailyBuffer(date)).containsEntry(postId, 2L);
    }

    @Test
    @SuppressWarnings("unchecked")
    void jdbcPostViewRepositoryAdapter_batchUpsertAndQueries() {
        JdbcPostViewRepositoryAdapter adapter = new JdbcPostViewRepositoryAdapter(jdbcTemplate);
        UUID postId = UUID.randomUUID();
        LocalDate date = LocalDate.of(2026, 12, 27);

        adapter.batchUpsertDailyViews(date, Map.of());
        adapter.batchUpsertDailyViews(date, Map.of(postId, 3L));
        verify(jdbcTemplate).batchUpdate(anyString(), anyList());

        when(jdbcTemplate.query(anyString(), any(RowMapper.class), any(Date.class), any(Date.class)))
                .thenReturn(List.of());
        assertThat(adapter.findDailyViews(date, date)).isEmpty();

        when(jdbcTemplate.query(anyString(), any(RowMapper.class), any(Date.class), any(Date.class), eq(5)))
                .thenReturn(List.of());
        assertThat(adapter.findTopPosts(date, date, 5)).isEmpty();

        when(jdbcTemplate.queryForObject(anyString(), eq(Long.class))).thenReturn(7L);
        assertThat(adapter.countActiveSubscribers()).isEqualTo(7L);
        assertThat(adapter.countOpenCommentReports()).isEqualTo(7L);
        assertThat(adapter.countVisibleAndHiddenComments()).isEqualTo(7L);

        when(jdbcTemplate.query(anyString(), any(RowMapper.class), eq(5))).thenReturn(List.of());
        assertThat(adapter.findRecentComments(5)).isEmpty();
    }

    @Test
    void controllersAndScheduler_delegateProperly() {
        AnalyticsController analyticsController = new AnalyticsController(trackPostViewUseCase);
        UUID postId = UUID.randomUUID();
        when(httpRequest.getHeader("X-Forwarded-For")).thenReturn("10.0.0.1, 10.0.0.2");

        ResponseEntity<Void> trackResp = analyticsController.trackPostView(postId, "Mozilla/5.0", httpRequest);
        assertThat(trackResp.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        verify(trackPostViewUseCase).execute(postId, "Mozilla/5.0", "10.0.0.1");

        AdminAnalyticsController adminController = new AdminAnalyticsController(getAnalyticsOverviewUseCase);
        AnalyticsOverview overview = new AnalyticsOverview("30d", 10, 5, 2, 0, 5, List.of(), List.of(), List.of());
        when(getAnalyticsOverviewUseCase.execute("30d")).thenReturn(overview);

        ResponseEntity<ApiResponse<AnalyticsOverviewResponse>> adminResp = adminController.getOverview("30d");
        assertThat(adminResp.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(adminResp.getBody().data().totalViews()).isEqualTo(10L);

        PostViewFlushScheduler scheduler = new PostViewFlushScheduler(flushPostViewsUseCase);
        scheduler.flushBufferedViews();
        verify(flushPostViewsUseCase).execute();
    }
}
