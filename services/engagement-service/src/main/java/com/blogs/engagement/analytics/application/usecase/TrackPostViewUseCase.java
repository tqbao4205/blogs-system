package com.blogs.engagement.analytics.application.usecase;

import com.blogs.engagement.analytics.application.port.ViewTrackingPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

/**
 * UC-70: Ghi nhận lượt xem bài viết bất đồng bộ.
 * Lọc bot phổ biến, chống spam F5 trong 30 phút bằng Redis SET NX và tăng buffer theo ngày.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TrackPostViewUseCase {

    static final Duration DEDUP_TTL = Duration.ofMinutes(30);

    private static final List<String> BOT_SIGNATURES = List.of(
            "bot", "crawler", "spider", "slurp", "curl", "wget",
            "python-requests", "httpclient", "headlesschrome", "lighthouse"
    );

    private final ViewTrackingPort viewTrackingPort;

    /**
     * Ghi nhận 1 lượt xem nếu không phải bot và chưa bị trùng trong 30 phút.
     * Fail-open: lỗi Redis chỉ log cảnh báo, không làm gián đoạn trải nghiệm đọc bài.
     */
    public void execute(UUID postId, String userAgent, String clientIp) {
        if (postId == null || isBot(userAgent)) {
            return;
        }
        try {
            LocalDate today = LocalDate.now(ZoneOffset.UTC);
            String viewerHash = sha256(normalize(clientIp) + "|" + normalize(userAgent) + "|" + today);
            if (viewTrackingPort.tryAcquireDedup(postId, viewerHash, DEDUP_TTL)) {
                viewTrackingPort.incrementDailyBuffer(today, postId);
            }
        } catch (Exception e) {
            log.warn("Failed to track post view in Redis for postId={}: {}", postId, e.getMessage());
        }
    }

    private static boolean isBot(String userAgent) {
        if (userAgent == null || userAgent.isBlank()) {
            return true;
        }
        String lower = userAgent.toLowerCase(Locale.ROOT);
        return BOT_SIGNATURES.stream().anyMatch(lower::contains);
    }

    private static String normalize(String value) {
        return value == null ? "" : value.trim();
    }

    private static String sha256(String input) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256")
                    .digest(input.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }
}
