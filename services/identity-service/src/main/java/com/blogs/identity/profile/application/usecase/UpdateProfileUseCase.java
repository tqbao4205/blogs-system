package com.blogs.identity.profile.application.usecase;

import com.blogs.common.redis.SafeCacheService;
import com.blogs.common.storage.ObjectStorageService;
import com.blogs.identity.shared.application.command.UpdateProfileCommand;
import com.blogs.identity.shared.application.port.DomainEventPublisherPort;
import com.blogs.identity.shared.application.query.ProfileResult;
import com.blogs.identity.shared.domain.event.ProfileUpdatedEvent;
import com.blogs.identity.shared.domain.exception.UserNotFoundException;
import com.blogs.identity.shared.domain.model.UserAccount;
import com.blogs.identity.shared.domain.repository.UserAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

/**
 * Use case cập nhật hồ sơ cá nhân (tên, bio, avatar MinIO), xóa cache Redis và phát event PROFILE_UPDATED qua Outbox.
 */
@Service
@RequiredArgsConstructor
public class UpdateProfileUseCase {

    private static final long MAX_AVATAR_BYTES = 2L * 1024 * 1024;
    private static final Set<String> ALLOWED_AVATAR_TYPES = Set.of(
            "image/jpeg", "image/png", "image/webp", "image/avif"
    );

    private final UserAccountRepository userAccountRepository;
    private final ObjectStorageService objectStorageService;
    private final SafeCacheService safeCacheService;
    private final DomainEventPublisherPort eventPublisherPort;

    @Transactional
    public ProfileResult execute(UpdateProfileCommand command) {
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

        safeCacheService.evict(GetProfileUseCase.cacheKey(user.getId()));

        eventPublisherPort.publish(new ProfileUpdatedEvent(
                UUID.randomUUID(),
                user.getId(),
                user.getDisplayName(),
                user.getAvatarUrl(),
                now
        ));

        return ProfileResult.from(user);
    }

    private void validateAvatar(UpdateProfileCommand command) {
        if (command.avatarSize() > MAX_AVATAR_BYTES) {
            throw new IllegalArgumentException("Avatar size must not exceed 2MB");
        }
        if (command.avatarContentType() == null || !ALLOWED_AVATAR_TYPES.contains(command.avatarContentType())) {
            throw new IllegalArgumentException("Unsupported avatar content type: " + command.avatarContentType());
        }
    }
}
