package com.blogs.engagement.analytics.application.port;

import java.time.Duration;
import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

/**
 * Port trừu tượng hóa Redis cho luồng ghi nhận và đệm lượt xem bài viết (UC-70).
 */
public interface ViewTrackingPort {

    /**
     * Kiểm tra và đặt khóa chống trùng lượt xem (SET NX EX).
     * Trả về true nếu đây là lượt xem hợp lệ mới, false nếu đã tồn tại trong cửa sổ TTL.
     */
    boolean tryAcquireDedup(UUID postId, String viewerHash, Duration ttl);

    /** Tăng bộ đếm đệm lượt xem theo ngày trên Redis. */
    void incrementDailyBuffer(LocalDate date, UUID postId);

    /**
     * Lấy và xóa nguyên tử (atomic RENAME + HGETALL + DEL) toàn bộ buffer của một ngày để flush xuống DB.
     */
    Map<UUID, Long> drainDailyBuffer(LocalDate date);

    /** Đọc nhanh buffer hiện tại của một ngày (không xóa) để cộng gộp real-time cho Dashboard. */
    Map<UUID, Long> peekDailyBuffer(LocalDate date);
}
