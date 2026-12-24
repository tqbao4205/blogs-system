package com.blogs.identity.application.usecase.profile;

import com.blogs.common.redis.SafeCacheService;
import com.blogs.identity.application.query.ProfileResult;
import com.blogs.identity.domain.exception.UserNotFoundException;
import com.blogs.identity.domain.repository.UserAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.UUID;

/**
 * Use case lấy thông tin hồ sơ người dùng theo userId (có cache Redis).
 */
@Service
@RequiredArgsConstructor
public class GetProfileUseCase {

    static final Duration PROFILE_CACHE_TTL = Duration.ofMinutes(15);

    private final UserAccountRepository userAccountRepository;
    private final SafeCacheService safeCacheService;

    @Transactional(readOnly = true)
    public ProfileResult execute(UUID userId) {
        return safeCacheService.getOrLoad(
                cacheKey(userId),
                ProfileResult.class,
                PROFILE_CACHE_TTL,
                () -> userAccountRepository.findById(userId).map(ProfileResult::from).orElse(null)
        ).orElseThrow(() -> new UserNotFoundException(userId.toString()));
    }

    static String cacheKey(UUID userId) {
        return "identity:profile:" + userId;
    }
}
