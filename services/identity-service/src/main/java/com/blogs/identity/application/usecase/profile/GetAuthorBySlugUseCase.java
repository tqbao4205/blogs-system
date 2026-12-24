package com.blogs.identity.application.usecase.profile;

import com.blogs.common.redis.SafeCacheService;
import com.blogs.identity.application.query.PublicAuthorResult;
import com.blogs.identity.domain.exception.UserNotFoundException;
import com.blogs.identity.domain.model.AccountStatus;
import com.blogs.identity.domain.model.Role;
import com.blogs.identity.domain.repository.UserAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Use case lấy thông tin tác giả công khai theo slug (chỉ ADMIN đang ACTIVE, có cache Redis).
 */
@Service
@RequiredArgsConstructor
public class GetAuthorBySlugUseCase {

    private final UserAccountRepository userAccountRepository;
    private final SafeCacheService safeCacheService;

    @Transactional(readOnly = true)
    public PublicAuthorResult execute(String slug) {
        return safeCacheService.getOrLoad(
                "identity:author:" + slug,
                PublicAuthorResult.class,
                GetProfileUseCase.PROFILE_CACHE_TTL,
                () -> userAccountRepository.findBySlug(slug)
                        .filter(u -> u.getRole() == Role.ADMIN && u.getStatus() == AccountStatus.ACTIVE)
                        .map(u -> new PublicAuthorResult(
                                u.getDisplayName(), u.getSlug(), u.getBio(), u.getAvatarUrl(), u.getSocialLinks()
                        ))
                        .orElse(null)
        ).orElseThrow(() -> new UserNotFoundException(slug));
    }
}
