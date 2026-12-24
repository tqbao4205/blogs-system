package com.blogs.identity.profile.interfaces.rest;

import com.blogs.common.web.ApiResponse;
import com.blogs.identity.shared.application.query.PublicAuthorResult;
import com.blogs.identity.profile.application.usecase.GetAuthorBySlugUseCase;
import com.blogs.identity.shared.infrastructure.persistence.repository.SpringDataUserAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/authors")
@RequiredArgsConstructor
public class AuthorController {

    private final GetAuthorBySlugUseCase getAuthorBySlugUseCase;
    private final SpringDataUserAccountRepository userAccountRepository;

    /** Thông tin hiển thị công khai tối giản của một tác giả/người bình luận. */
    public record AuthorSummary(UUID userId, String displayName, String avatarUrl) {
    }

    @GetMapping("/{slug}")
    public ResponseEntity<ApiResponse<PublicAuthorResult>> getAuthor(@PathVariable String slug) {
        return ResponseEntity.ok(ApiResponse.ok(getAuthorBySlugUseCase.execute(slug)));
    }

    /**
     * Batch lookup tên hiển thị và avatar của nhiều người dùng theo danh sách userId.
     * Dùng cho engagement-service hiển thị người bình luận (kèm cache Redis).
     */
    @PostMapping("/batch")
    public ResponseEntity<ApiResponse<Map<UUID, AuthorSummary>>> getAuthorsBatch(@RequestBody List<UUID> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return ResponseEntity.ok(ApiResponse.ok(Map.of()));
        }
        Map<UUID, AuthorSummary> map = userAccountRepository.findAllById(userIds).stream()
                .collect(Collectors.toMap(
                        u -> u.getId(),
                        u -> new AuthorSummary(u.getId(), u.getDisplayName(), u.getAvatarUrl()),
                        (a, b) -> a
                ));
        return ResponseEntity.ok(ApiResponse.ok(map));
    }
}
