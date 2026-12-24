package com.blogs.identity.verification.application.usecase;

import com.blogs.common.redis.SafeCacheService;
import com.blogs.identity.shared.application.port.ActionTokenStorePort;
import com.blogs.identity.shared.domain.exception.UserNotFoundException;
import com.blogs.identity.shared.domain.model.UserAccount;
import com.blogs.identity.shared.domain.repository.UserAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

/** Use case xác thực email bằng token 1 lần. */
@Service
@RequiredArgsConstructor
public class VerifyEmailUseCase {

    private final UserAccountRepository userAccountRepository;
    private final ActionTokenStorePort actionTokenStorePort;
    private final SafeCacheService safeCacheService;

    @Transactional
    public void execute(String rawToken) {
        UUID userId = actionTokenStorePort.consumeToken(ResendVerificationUseCase.TOKEN_PURPOSE, rawToken)
                .orElseThrow(() -> new IllegalArgumentException("Invalid or expired verification token"));
        UserAccount user = userAccountRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId.toString()));
        user.markEmailVerified(Instant.now());
        userAccountRepository.save(user);
        safeCacheService.evict("identity:profile:" + user.getId());
    }
}
