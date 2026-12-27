package com.blogs.engagement.analytics.interfaces.rest;

import com.blogs.engagement.analytics.application.usecase.TrackPostViewUseCase;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/**
 * REST Controller công khai ghi nhận lượt xem bài viết (UC-70).
 */
@RestController
@RequestMapping("/api/v1/analytics")
@RequiredArgsConstructor
public class AnalyticsController {

    private final TrackPostViewUseCase trackPostViewUseCase;

    /**
     * UC-70: Nhận sự kiện xem bài viết, chống lặp 30 phút qua Redis và trả 204 No Content.
     */
    @PostMapping("/posts/{postId}/view")
    public ResponseEntity<Void> trackPostView(
            @PathVariable UUID postId,
            @RequestHeader(value = "User-Agent", required = false) String userAgent,
            HttpServletRequest request
    ) {
        String forwarded = request.getHeader("X-Forwarded-For");
        String clientIp = (forwarded != null && !forwarded.isBlank())
                ? forwarded.split(",")[0].trim()
                : request.getRemoteAddr();
        trackPostViewUseCase.execute(postId, userAgent, clientIp);
        return ResponseEntity.noContent().build();
    }
}
