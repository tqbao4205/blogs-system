package com.blogs.identity.application.usecase;

import com.blogs.common.redis.SafeCacheService;
import com.blogs.identity.application.port.ActionTokenStorePort;
import com.blogs.identity.application.port.DomainEventPublisherPort;
import com.blogs.identity.domain.event.VerificationEmailRequestedEvent;
import com.blogs.identity.domain.exception.UserNotFoundException;
import com.blogs.identity.domain.model.UserAccount;
import com.blogs.identity.domain.repository.UserAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EmailVerificationUseCase {

    static final String TOKEN_PURPOSE = "verify";
    private static final Duration VERIFY_TOKEN_TTL = Duration.ofHours(24);

    private final UserAccountRepository userAccountRepository;
    private final ActionTokenStorePort actionTokenStorePort;
    private final DomainEventPublisherPort eventPublisherPort;
    private final SafeCacheService safeCacheService;

    @Transactional
    public void resendVerification(UUID userId) {
        UserAccount user = userAccountRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId.toString()));

        if (user.isEmailVerified()) {
            throw new IllegalStateException("Email is already verified");
        }

        String token = actionTokenStorePort.issueToken(TOKEN_PURPOSE, user.getId(), VERIFY_TOKEN_TTL);
        eventPublisherPort.publish(new VerificationEmailRequestedEvent(
                UUID.randomUUID(),
                user.getId(),
                user.getEmail().value(),
                user.getDisplayName(),
                token,
                Instant.now()
        ));
    }

    @Transactional
    public void verifyEmail(String rawToken) {
        UUID userId = actionTokenStorePort.consumeToken(TOKEN_PURPOSE, rawToken)
                .orElseThrow(() -> new IllegalArgumentException("Invalid or expired verification token"));

        UserAccount user = userAccountRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId.toString()));

        user.markEmailVerified(Instant.now());
        userAccountRepository.save(user);
        safeCacheService.evict("identity:profile:" + user.getId());
    }
}
