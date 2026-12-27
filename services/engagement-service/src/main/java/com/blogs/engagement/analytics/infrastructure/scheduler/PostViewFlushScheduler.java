package com.blogs.engagement.analytics.infrastructure.scheduler;

import com.blogs.engagement.analytics.application.usecase.FlushPostViewsUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Worker định kỳ mỗi 5 phút xả bộ đếm lượt xem từ Redis xuống post_views_daily (UC-70).
 */
@Component
@RequiredArgsConstructor
public class PostViewFlushScheduler {

    private final FlushPostViewsUseCase flushPostViewsUseCase;

    @Scheduled(fixedDelayString = "${app.analytics.flush-interval-ms:300000}")
    public void flushBufferedViews() {
        flushPostViewsUseCase.execute();
    }
}
