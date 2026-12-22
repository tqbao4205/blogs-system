package com.blogs.identity.interfaces.rest;

import com.blogs.common.web.ApiResponse;
import com.blogs.identity.application.command.ChangePasswordCommand;
import com.blogs.identity.application.command.LogoutCommand;
import com.blogs.identity.application.command.RegisterMemberCommand;
import com.blogs.identity.application.command.RegisterMemberResult;
import com.blogs.identity.application.usecase.ChangePasswordUseCase;
import com.blogs.identity.application.usecase.LogoutUseCase;
import com.blogs.identity.application.usecase.RegisterMemberUseCase;
import com.blogs.identity.interfaces.rest.dto.ChangePasswordRequest;
import com.blogs.identity.interfaces.rest.dto.LogoutRequest;
import com.blogs.identity.interfaces.rest.dto.RegisterRequest;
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

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final RegisterMemberUseCase registerMemberUseCase;
    private final LogoutUseCase logoutUseCase;
    private final ChangePasswordUseCase changePasswordUseCase;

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
