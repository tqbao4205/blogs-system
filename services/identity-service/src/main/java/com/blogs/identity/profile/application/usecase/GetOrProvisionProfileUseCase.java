package com.blogs.identity.profile.application.usecase;

import com.blogs.common.redis.SafeCacheService;
import com.blogs.identity.shared.application.port.DomainEventPublisherPort;
import com.blogs.identity.shared.application.query.ProfileResult;
import com.blogs.identity.shared.domain.event.UserRegisteredEvent;
import com.blogs.identity.shared.domain.exception.UserNotFoundException;
import com.blogs.identity.shared.domain.model.Email;
import com.blogs.identity.shared.domain.model.UserAccount;
import com.blogs.identity.shared.domain.repository.UserAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

/**
 * Use case lấy profile hiện tại hoặc tự động khởi tạo user mới từ JWT (JIT provisioning).
 */
@Service
@RequiredArgsConstructor
public class GetOrProvisionProfileUseCase {

    private final UserAccountRepository userAccountRepository;
    private final SafeCacheService safeCacheService;
    private final DomainEventPublisherPort eventPublisherPort;

    @Transactional
    public ProfileResult execute(UUID userId, String email, String displayName, boolean emailVerified) {
        return safeCacheService.getOrLoad(
                GetProfileUseCase.cacheKey(userId),
                ProfileResult.class,
                GetProfileUseCase.PROFILE_CACHE_TTL,
                () -> userAccountRepository.findById(userId)
                        .map(ProfileResult::from)
                        .orElseGet(() -> provisionFromJwt(userId, email, displayName, emailVerified))
        ).orElseThrow(() -> new UserNotFoundException(userId.toString()));
    }

    private ProfileResult provisionFromJwt(UUID userId, String rawEmail, String rawDisplayName, boolean emailVerified) {
        Email email = new Email(rawEmail);
        String name = (rawDisplayName == null || rawDisplayName.isBlank())
                ? email.value().substring(0, email.value().indexOf('@'))
                : rawDisplayName.trim();
        if (name.length() < 2) {
            name = name + " User";
        }
        Instant now = Instant.now();
        UserAccount user = UserAccount.registerMember(userId, email, name, now);
        if (emailVerified) {
            user.markEmailVerified(now);
        }
        userAccountRepository.save(user);
        eventPublisherPort.publish(new UserRegisteredEvent(
                UUID.randomUUID(),
                user.getId(),
                user.getEmail().value(),
                user.getDisplayName(),
                user.getRole().toKeycloakRole(),
                now
        ));
        return ProfileResult.from(user);
    }
}
