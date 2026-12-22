package com.blogs.identity.application.usecase;

import com.blogs.common.redis.SafeCacheService;
import com.blogs.common.storage.ObjectStorageService;
import com.blogs.identity.application.command.UpdateProfileCommand;
import com.blogs.identity.application.port.DomainEventPublisherPort;
import com.blogs.identity.application.query.ProfileResult;
import com.blogs.identity.domain.event.ProfileUpdatedEvent;
import com.blogs.identity.domain.model.Email;
import com.blogs.identity.domain.model.UserAccount;
import com.blogs.identity.domain.repository.UserAccountRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.ByteArrayInputStream;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProfileUseCaseTest {

    @Mock
    private UserAccountRepository userAccountRepository;
    @Mock
    private ObjectStorageService objectStorageService;
    @Mock
    private SafeCacheService safeCacheService;
    @Mock
    private DomainEventPublisherPort eventPublisherPort;

    @InjectMocks
    private ProfileUseCase useCase;

    @Test
    void updatesProfileWithAvatarAndEvictsCache() {
        UUID id = UUID.randomUUID();
        UserAccount user = UserAccount.registerMember(id, new Email("alice@example.com"), "Alice", Instant.now());
        when(userAccountRepository.findById(id)).thenReturn(Optional.of(user));
        when(objectStorageService.upload(anyString(), any(), eq("image/png"), anyLong()))
                .thenReturn("http://localhost:9000/blogs-media/avatars/test.png");

        ProfileResult result = useCase.updateProfile(new UpdateProfileCommand(
                id, "Alice New", "My bio",
                new ByteArrayInputStream(new byte[]{1, 2, 3}),
                "image/png", 3L, "png"
        ));

        assertThat(result.displayName()).isEqualTo("Alice New");
        assertThat(result.avatarUrl()).isEqualTo("http://localhost:9000/blogs-media/avatars/test.png");
        verify(safeCacheService).evict("identity:profile:" + id);
        verify(eventPublisherPort).publish(any(ProfileUpdatedEvent.class));
    }

    @Test
    void rejectsOversizedAvatar() {
        UUID id = UUID.randomUUID();
        UserAccount user = UserAccount.registerMember(id, new Email("alice@example.com"), "Alice", Instant.now());
        when(userAccountRepository.findById(id)).thenReturn(Optional.of(user));

        assertThatThrownBy(() -> useCase.updateProfile(new UpdateProfileCommand(
                id, "Alice New", null,
                new ByteArrayInputStream(new byte[]{1}),
                "image/png", 3L * 1024 * 1024, "png"
        ))).isInstanceOf(IllegalArgumentException.class);
    }
}
