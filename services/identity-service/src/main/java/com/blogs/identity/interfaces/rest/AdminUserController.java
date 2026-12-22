package com.blogs.identity.interfaces.rest;

import com.blogs.common.web.ApiResponse;
import com.blogs.identity.application.query.AdminUserSummary;
import com.blogs.identity.application.usecase.AdminUserUseCase;
import com.blogs.identity.domain.model.AccountStatus;
import com.blogs.identity.domain.model.AuditLog;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin")
@PreAuthorize("hasAuthority('user:manage')")
@RequiredArgsConstructor
public class AdminUserController {

    private final AdminUserUseCase adminUserUseCase;

    @GetMapping("/users")
    public ResponseEntity<ApiResponse<List<AdminUserSummary>>> listUsers(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String email,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        AccountStatus parsedStatus = (status == null || status.isBlank()) ? null : AccountStatus.fromDbValue(status);
        return ResponseEntity.ok(ApiResponse.ok(adminUserUseCase.listUsers(parsedStatus, email, page, size)));
    }

    @GetMapping("/users/{id}")
    public ResponseEntity<ApiResponse<AdminUserSummary>> getUser(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(adminUserUseCase.getUser(id)));
    }

    @PostMapping("/users/{id}/suspend")
    public ResponseEntity<ApiResponse<AdminUserSummary>> suspendUser(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID id,
            HttpServletRequest httpRequest
    ) {
        UUID actorId = UUID.fromString(jwt.getSubject());
        AdminUserSummary result = adminUserUseCase.suspendUser(
                actorId, id, httpRequest.getRemoteAddr(), httpRequest.getHeader("User-Agent")
        );
        return ResponseEntity.ok(ApiResponse.ok("Member suspended", result));
    }

    @PostMapping("/users/{id}/activate")
    public ResponseEntity<ApiResponse<AdminUserSummary>> activateUser(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID id,
            HttpServletRequest httpRequest
    ) {
        UUID actorId = UUID.fromString(jwt.getSubject());
        AdminUserSummary result = adminUserUseCase.activateUser(
                actorId, id, httpRequest.getRemoteAddr(), httpRequest.getHeader("User-Agent")
        );
        return ResponseEntity.ok(ApiResponse.ok("Member activated", result));
    }

    @GetMapping("/audit-logs")
    public ResponseEntity<ApiResponse<List<AuditLog>>> getRecentAuditLogs(
            @RequestParam(defaultValue = "50") int limit
    ) {
        return ResponseEntity.ok(ApiResponse.ok(adminUserUseCase.getRecentAuditLogs(limit)));
    }
}
