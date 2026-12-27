package com.blogs.engagement.newsletter.interfaces.rest;

import com.blogs.common.web.ApiResponse;
import com.blogs.engagement.newsletter.application.query.SubscriberResult;
import com.blogs.engagement.newsletter.application.usecase.SubscribeNewsletterUseCase;
import com.blogs.engagement.newsletter.interfaces.rest.dto.SubscribeNewsletterRequest;
import com.blogs.engagement.newsletter.interfaces.rest.dto.SubscriberResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/**
 * REST Controller công khai cho tính năng Newsletter của độc giả (UC-26, UC-27, UC-29).
 */
@RestController
@RequestMapping("/api/v1/newsletter")
@RequiredArgsConstructor
public class NewsletterController {

    /** Use case UC-26: đăng ký nhận Newsletter (Double Opt-in). */
    private final SubscribeNewsletterUseCase subscribeNewsletterUseCase;

    /**
     * UC-26: Đăng ký nhận bản tin qua email.
     * Endpoint công khai: nếu đã đăng nhập sẽ gắn thêm userId từ JWT, chưa đăng nhập thì userId = null.
     */
    @PostMapping("/subscribe")
    public ResponseEntity<ApiResponse<SubscriberResponse>> subscribe(
            @Valid @RequestBody SubscribeNewsletterRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {
        UUID userId = jwt != null && jwt.getSubject() != null ? UUID.fromString(jwt.getSubject()) : null;
        SubscriberResult result = subscribeNewsletterUseCase.execute(request.email(), userId);
        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body(ApiResponse.ok("Please check your email to confirm your subscription", SubscriberResponse.from(result)));
    }
}
