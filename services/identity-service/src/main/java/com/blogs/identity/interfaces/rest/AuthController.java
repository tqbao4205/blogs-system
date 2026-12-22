package com.blogs.identity.interfaces.rest;

import com.blogs.common.web.ApiResponse;
import com.blogs.identity.application.command.ChangePasswordCommand;
import com.blogs.identity.application.command.LoginCommand;
import com.blogs.identity.application.command.LogoutCommand;
import com.blogs.identity.application.command.RegisterMemberCommand;
import com.blogs.identity.application.command.RegisterMemberResult;
import com.blogs.identity.application.command.TokenResponse;
import com.blogs.identity.application.usecase.AuthFacadeUseCase;
import com.blogs.identity.application.usecase.ChangePasswordUseCase;
import com.blogs.identity.application.usecase.EmailVerificationUseCase;
import com.blogs.identity.application.usecase.LogoutUseCase;
import com.blogs.identity.application.usecase.PasswordResetUseCase;
import com.blogs.identity.application.usecase.RegisterMemberUseCase;
import com.blogs.identity.interfaces.rest.dto.ChangePasswordRequest;
import com.blogs.identity.interfaces.rest.dto.ForgotPasswordRequest;
import com.blogs.identity.interfaces.rest.dto.LoginRequest;
import com.blogs.identity.interfaces.rest.dto.LogoutRequest;
import com.blogs.identity.interfaces.rest.dto.RefreshTokenRequest;
import com.blogs.identity.interfaces.rest.dto.RegisterRequest;
import com.blogs.identity.interfaces.rest.dto.ResetPasswordRequest;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final RegisterMemberUseCase registerMemberUseCase;
    private final AuthFacadeUseCase authFacadeUseCase;
    private final EmailVerificationUseCase emailVerificationUseCase;
    private final PasswordResetUseCase passwordResetUseCase;
    private final LogoutUseCase logoutUseCase;
    private final ChangePasswordUseCase changePasswordUseCase;

    @PostMapping("/forgot-password")
    @RateLimiter(name = "auth-forgot-password")
    public ResponseEntity<ApiResponse<Void>> forgotPassword(
            @Valid @RequestBody ForgotPasswordRequest request,
            HttpServletRequest httpRequest
    ) {
        passwordResetUseCase.requestPasswordReset(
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
        passwordResetUseCase.resetPassword(
                request.token(), request.newPassword(),
                httpRequest.getRemoteAddr(), httpRequest.getHeader("User-Agent")
        );
        return ResponseEntity.ok(ApiResponse.okMessage("Password reset successfully"));
    }

    @PostMapping("/resend-verification")
    @RateLimiter(name = "auth-resend-verify")
    public ResponseEntity<ApiResponse<Void>> resendVerification(@AuthenticationPrincipal Jwt jwt) {
        emailVerificationUseCase.resendVerification(UUID.fromString(jwt.getSubject()));
        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body(ApiResponse.okMessage("Verification email queued"));
    }

    @PostMapping("/verify-email")
    public ResponseEntity<ApiResponse<Void>> verifyEmail(@RequestParam String token) {
        emailVerificationUseCase.verifyEmail(token);
        return ResponseEntity.ok(ApiResponse.okMessage("Email verified successfully"));
    }

    @PostMapping("/login")
    @RateLimiter(name = "auth-login")
    public ResponseEntity<ApiResponse<TokenResponse>> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest httpRequest
    ) {
        TokenResponse tokens = authFacadeUseCase.loginMember(new LoginCommand(
                request.email(), request.password(),
                httpRequest.getRemoteAddr(), httpRequest.getHeader("User-Agent")
        ));
        return ResponseEntity.ok(ApiResponse.ok("Login successful", tokens));
    }

    @PostMapping("/admin/login")
    @RateLimiter(name = "auth-login")
    public ResponseEntity<ApiResponse<TokenResponse>> loginAdmin(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest httpRequest
    ) {
        TokenResponse tokens = authFacadeUseCase.loginAdmin(new LoginCommand(
                request.email(), request.password(),
                httpRequest.getRemoteAddr(), httpRequest.getHeader("User-Agent")
        ));
        return ResponseEntity.ok(ApiResponse.ok("Admin login successful", tokens));
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<TokenResponse>> refresh(@Valid @RequestBody RefreshTokenRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Token refreshed", authFacadeUseCase.refresh(request.refreshToken())));
    }

    @GetMapping("/oauth/{provider}")
    public ResponseEntity<ApiResponse<Map<String, String>>> oauthAuthorizeUrl(
            @PathVariable String provider,
            @RequestParam String redirectUri
    ) {
        String url = authFacadeUseCase.getOAuthUrl(provider, redirectUri);
        return ResponseEntity.ok(ApiResponse.ok(Map.of("authorizationUrl", url)));
    }

    @PostMapping("/register")
    @RateLimiter(name = "auth-register")
    public ResponseEntity<ApiResponse<RegisterMemberResult>> register(@Valid @RequestBody RegisterRequest request) {
        RegisterMemberResult result = registerMemberUseCase.execute(
                new RegisterMemberCommand(request.displayName(), request.email(), request.password())
        );
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Member registered successfully", result));
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(
            @AuthenticationPrincipal Jwt jwt,
            @RequestBody(required = false) LogoutRequest request
    ) {
        UUID userId = UUID.fromString(jwt.getSubject());
        Duration remainingTtl = jwt.getExpiresAt() == null
                ? Duration.ZERO
                : Duration.between(Instant.now(), jwt.getExpiresAt());
        boolean allDevices = request != null && request.allDevices();

        logoutUseCase.execute(new LogoutCommand(userId, jwt.getId(), remainingTtl, allDevices));
        return ResponseEntity.ok(ApiResponse.okMessage("Logged out successfully"));
    }

    @PostMapping("/change-password")
    public ResponseEntity<ApiResponse<Void>> changePassword(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody ChangePasswordRequest request,
            HttpServletRequest httpRequest
    ) {
        UUID userId = UUID.fromString(jwt.getSubject());
        String ipAddress = httpRequest.getRemoteAddr();
        String userAgent = httpRequest.getHeader("User-Agent");

        changePasswordUseCase.execute(new ChangePasswordCommand(userId, request.newPassword(), ipAddress, userAgent));
        return ResponseEntity.ok(ApiResponse.okMessage("Password changed successfully"));
    }
}
