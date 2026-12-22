package com.blogs.identity.application.usecase;

import com.blogs.common.redis.SafeCacheService;
import com.blogs.common.storage.ObjectStorageService;
import com.blogs.identity.application.command.UpdateProfileCommand;
import com.blogs.identity.application.port.DomainEventPublisherPort;
import com.blogs.identity.application.query.ProfileResult;
import com.blogs.identity.application.query.PublicAuthorResult;
import com.blogs.identity.domain.event.ProfileUpdatedEvent;
import com.blogs.identity.domain.event.UserRegisteredEvent;
import com.blogs.identity.domain.exception.UserNotFoundException;
import com.blogs.identity.domain.model.AccountStatus;
import com.blogs.identity.domain.model.Email;
import com.blogs.identity.domain.model.Role;
import com.blogs.identity.domain.model.UserAccount;
import com.blogs.identity.domain.repository.UserAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProfileUseCase {

    private static final long MAX_AVATAR_BYTES = 2L * 1024 * 1024;
    private static final Set<String> ALLOWED_AVATAR_TYPES = Set.of(
            "image/jpeg", "image/png", "image/webp", "image/avif"
    );
    private static final Duration PROFILE_CACHE_TTL = Duration.ofMinutes(15);

    private final UserAccountRepository userAccountRepository;
    private final ObjectStorageService objectStorageService;
    private final SafeCacheService safeCacheService;
    private final DomainEventPublisherPort eventPublisherPort;

    @Transactional(readOnly = true)
    public ProfileResult getProfile(UUID userId) {
        return safeCacheService.getOrLoad(
                cacheKey(userId),
                ProfileResult.class,
                PROFILE_CACHE_TTL,
                () -> userAccountRepository.findById(userId).map(this::toResult).orElse(null)
        ).orElseThrow(() -> new UserNotFoundException(userId.toString()));
    }

    @Transactional(readOnly = true)
    public PublicAuthorResult getAuthorBySlug(String slug) {
        return safeCacheService.getOrLoad(
                "identity:author:" + slug,
                PublicAuthorResult.class,
                PROFILE_CACHE_TTL,
                () -> userAccountRepository.findBySlug(slug)
                        .filter(u -> u.getRole() == Role.ADMIN && u.getStatus() == AccountStatus.ACTIVE)
                        .map(u -> new PublicAuthorResult(
                                u.getDisplayName(), u.getSlug(), u.getBio(), u.getAvatarUrl(), u.getSocialLinks()
                        ))
                        .orElse(null)
        ).orElseThrow(() -> new UserNotFoundException(slug));
    }

    @Transactional
    public ProfileResult getOrProvisionProfile(UUID userId, String email, String displayName, boolean emailVerified) {
        return safeCacheService.getOrLoad(
                cacheKey(userId),
                ProfileResult.class,
                PROFILE_CACHE_TTL,
                () -> userAccountRepository.findById(userId)
                        .map(this::toResult)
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
        return toResult(user);
    }

    @Transactional
    public ProfileResult updateProfile(UpdateProfileCommand command) {
        UserAccount user = userAccountRepository.findById(command.userId())
                .orElseThrow(() -> new UserNotFoundException(command.userId().toString()));

        String newAvatarUrl = null;
        if (command.hasNewAvatar()) {
            validateAvatar(command);
            String objectKey = "avatars/" + user.getId() + "/" + UUID.randomUUID() + "." + command.avatarExtension();
            newAvatarUrl = objectStorageService.upload(
                    objectKey,
                    command.avatarStream(),
                    command.avatarContentType(),
                    command.avatarSize()
            );
        }

        Instant now = Instant.now();
        user.updateProfile(command.displayName(), command.bio(), newAvatarUrl, now);
        userAccountRepository.save(user);

        safeCacheService.evict(cacheKey(user.getId()));

        eventPublisherPort.publish(new ProfileUpdatedEvent(
                UUID.randomUUID(),
                user.getId(),
                user.getDisplayName(),
                user.getAvatarUrl(),
                now
        ));

        return toResult(user);
    }

    private void validateAvatar(UpdateProfileCommand command) {
        if (command.avatarSize() > MAX_AVATAR_BYTES) {
            throw new IllegalArgumentException("Avatar size must not exceed 2MB");
        }
        if (command.avatarContentType() == null || !ALLOWED_AVATAR_TYPES.contains(command.avatarContentType())) {
            throw new IllegalArgumentException("Unsupported avatar content type: " + command.avatarContentType());
        }
    }

    private ProfileResult toResult(UserAccount user) {
        return new ProfileResult(
                user.getId(),
                user.getEmail().value(),
                user.getDisplayName(),
                user.getRole().toKeycloakRole(),
                user.isEmailVerified(),
                user.getBio(),
                user.getAvatarUrl(),
                user.getSlug(),
                user.getSocialLinks()
        );
    }

    private String cacheKey(UUID userId) {
        return "identity:profile:" + userId;
    }
}
