package com.blogs.engagement.analytics.domain.model;

import java.time.LocalDate;

/**
 * Số lượt xem tổng hợp theo từng ngày (dùng cho biểu đồ Analytics UC-69).
 */
public record DailyPostView(
        LocalDate date,
        long views
) {
}
