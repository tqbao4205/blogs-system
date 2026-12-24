package com.blogs.identity.application.usecase.verification;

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

/** Use case gửi lại email xác thực tài khoản (token TTL 24 giờ). */
@Service
@RequiredArgsConstructor
public class ResendVerificationUseCase {

    static final String TOKEN_PURPOSE = "verify";
    private static final Duration VERIFY_TOKEN_TTL = Duration.ofHours(24);

    private final UserAccountRepository userAccountRepository;
    private final ActionTokenStorePort actionTokenStorePort;
    private final DomainEventPublisherPort eventPublisherPort;

    @Transactional
    public void execute(UUID userId) {
        UserAccount user = userAccountRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId.toString()));
        if (user.isEmailVerified()) {
            throw new IllegalStateException("Email is already verified");
        }
        String token = actionTokenStorePort.issueToken(TOKEN_PURPOSE, user.getId(), VERIFY_TOKEN_TTL);
        eventPublisherPort.publish(new VerificationEmailRequestedEvent(
                UUID.randomUUID(), user.getId(), user.getEmail().value(), user.getDisplayName(), token, Instant.now()
        ));
    }
}
