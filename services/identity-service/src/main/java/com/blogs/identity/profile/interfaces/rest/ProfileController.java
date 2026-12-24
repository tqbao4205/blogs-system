package com.blogs.identity.profile.interfaces.rest;

import com.blogs.common.web.ApiResponse;
import com.blogs.identity.shared.application.command.UpdateProfileCommand;
import com.blogs.identity.shared.application.query.ProfileResult;
import com.blogs.identity.profile.application.usecase.GetOrProvisionProfileUseCase;
import com.blogs.identity.profile.application.usecase.GetProfileUseCase;
import com.blogs.identity.profile.application.usecase.UpdateProfileUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/profile")
@RequiredArgsConstructor
public class ProfileController {

    private final GetProfileUseCase getProfileUseCase;
    private final GetOrProvisionProfileUseCase getOrProvisionProfileUseCase;
    private final UpdateProfileUseCase updateProfileUseCase;

    @GetMapping("/me")
    @PreAuthorize("hasAuthority('profile:write')")
    public ResponseEntity<ApiResponse<ProfileResult>> getMyProfile(@AuthenticationPrincipal Jwt jwt) {
        UUID userId = UUID.fromString(jwt.getSubject());
        String email = jwt.getClaimAsString("email");
        if (email == null || email.isBlank()) {
            return ResponseEntity.ok(ApiResponse.ok(getProfileUseCase.execute(userId)));
        }
        String displayName = jwt.getClaimAsString("name");
        if (displayName == null || displayName.isBlank()) {
            displayName = jwt.getClaimAsString("preferred_username");
        }
        boolean emailVerified = Boolean.TRUE.equals(jwt.getClaimAsBoolean("email_verified"));
        return ResponseEntity.ok(ApiResponse.ok(
                getOrProvisionProfileUseCase.execute(userId, email, displayName, emailVerified)
        ));
    }

    @PutMapping(value = "/me", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAuthority('profile:write')")
    public ResponseEntity<ApiResponse<ProfileResult>> updateMyProfile(
            @AuthenticationPrincipal Jwt jwt,
            @RequestPart("displayName") String displayName,
            @RequestPart(value = "bio", required = false) String bio,
            @RequestPart(value = "avatar", required = false) MultipartFile avatar
    ) throws IOException {
        UUID userId = UUID.fromString(jwt.getSubject());
        InputStream stream = avatar != null && !avatar.isEmpty() ? avatar.getInputStream() : null;
        String contentType = avatar != null ? avatar.getContentType() : null;
        long size = avatar != null ? avatar.getSize() : 0;
        String extension = extractExtension(avatar);

        ProfileResult updated = updateProfileUseCase.execute(new UpdateProfileCommand(
                userId, displayName, bio, stream, contentType, size, extension
        ));
        return ResponseEntity.ok(ApiResponse.ok("Profile updated successfully", updated));
    }

    private String extractExtension(MultipartFile file) {
        if (file == null || file.getOriginalFilename() == null) {
            return "webp";
        }
        String name = file.getOriginalFilename();
        int idx = name.lastIndexOf('.');
        return idx >= 0 && idx < name.length() - 1 ? name.substring(idx + 1).toLowerCase() : "webp";
    }
}
