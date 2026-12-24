package com.blogs.identity.password.interfaces.rest;

import com.blogs.common.web.ApiResponse;
import com.blogs.identity.shared.application.command.ChangePasswordCommand;
import com.blogs.identity.password.application.usecase.ChangePasswordUseCase;
import com.blogs.identity.password.application.usecase.ForgotPasswordUseCase;
import com.blogs.identity.password.application.usecase.ResetPasswordUseCase;
import com.blogs.identity.shared.interfaces.rest.dto.ChangePasswordRequest;
import com.blogs.identity.shared.interfaces.rest.dto.ForgotPasswordRequest;
import com.blogs.identity.shared.interfaces.rest.dto.ResetPasswordRequest;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import jakarta.servlet.http.HttpServletRequest;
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

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class PasswordController {

    private final ForgotPasswordUseCase forgotPasswordUseCase;
    private final ResetPasswordUseCase resetPasswordUseCase;
    private final ChangePasswordUseCase changePasswordUseCase;

    @PostMapping("/forgot-password")
    @RateLimiter(name = "auth-forgot-password")
    public ResponseEntity<ApiResponse<Void>> forgotPassword(
            @Valid @RequestBody ForgotPasswordRequest request,
            HttpServletRequest httpRequest
    ) {
        forgotPasswordUseCase.execute(
                request.email(), httpRequest.getRemoteAddr(), httpRequest.getHeader("User-Agent")
        );
        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body(ApiResponse.okMessage("If the email exists, a password reset link has been sent"));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<ApiResponse<Void>> resetPassword(
            @Valid @RequestBody ResetPasswordRequest request,
            HttpServletRequest httpRequest
    ) {
        resetPasswordUseCase.execute(
                request.token(), request.newPassword(),
                httpRequest.getRemoteAddr(), httpRequest.getHeader("User-Agent")
        );
        return ResponseEntity.ok(ApiResponse.okMessage("Password reset successfully"));
    }

    @PostMapping("/change-password")
    public ResponseEntity<ApiResponse<Void>> changePassword(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody ChangePasswordRequest request,
            HttpServletRequest httpRequest
    ) {
        UUID userId = UUID.fromString(jwt.getSubject());
        changePasswordUseCase.execute(new ChangePasswordCommand(
                userId, request.newPassword(),
                httpRequest.getRemoteAddr(), httpRequest.getHeader("User-Agent")
        ));
        return ResponseEntity.ok(ApiResponse.okMessage("Password changed successfully"));
    }
}
