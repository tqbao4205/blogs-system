package com.blogs.identity.verification.interfaces.rest;

import com.blogs.common.web.ApiResponse;
import com.blogs.identity.verification.application.usecase.ResendVerificationUseCase;
import com.blogs.identity.verification.application.usecase.VerifyEmailUseCase;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class VerificationController {

    private final ResendVerificationUseCase resendVerificationUseCase;
    private final VerifyEmailUseCase verifyEmailUseCase;

    @PostMapping("/resend-verification")
    @RateLimiter(name = "auth-resend-verify")
    public ResponseEntity<ApiResponse<Void>> resendVerification(@AuthenticationPrincipal Jwt jwt) {
        resendVerificationUseCase.execute(UUID.fromString(jwt.getSubject()));
        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body(ApiResponse.okMessage("Verification email queued"));
    }

    @PostMapping("/verify-email")
    public ResponseEntity<ApiResponse<Void>> verifyEmail(@RequestParam String token) {
        verifyEmailUseCase.execute(token);
        return ResponseEntity.ok(ApiResponse.okMessage("Email verified successfully"));
    }
}
