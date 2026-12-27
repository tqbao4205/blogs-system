package com.blogs.engagement.analytics.application.usecase;

import com.blogs.engagement.analytics.application.port.ViewTrackingPort;
import com.blogs.engagement.analytics.domain.repository.PostViewRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.UUID;

/**
 * UC-70 (Background Flush): Đẩy bộ đếm lượt xem từ Redis xuống bảng post_views_daily theo lô.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FlushPostViewsUseCase {

    private final ViewTrackingPort viewTrackingPort;
    private final PostViewRepository postViewRepository;

    /**
     * Xả buffer của ngày hôm qua (tránh sót qua mốc 00:00 UTC) và ngày hôm nay xuống PostgreSQL.
     */
    @Transactional
    public int execute() {
        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        int flushed = flushDate(today.minusDays(1));
        flushed += flushDate(today);
        return flushed;
    }

    private int flushDate(LocalDate date) {
        Map<UUID, Long> counts = viewTrackingPort.drainDailyBuffer(date);
        if (counts.isEmpty()) {
            return 0;
        }
        postViewRepository.batchUpsertDailyViews(date, counts);
        int totalViews = counts.values().stream().mapToInt(Long::intValue).sum();
        log.info("Flushed {} post view records ({} views) for date={}", counts.size(), totalViews, date);
        return totalViews;
    }
}
