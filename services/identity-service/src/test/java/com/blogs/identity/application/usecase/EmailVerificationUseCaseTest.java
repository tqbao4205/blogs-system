package com.blogs.identity.application.usecase;

import com.blogs.common.redis.SafeCacheService;
import com.blogs.identity.application.port.ActionTokenStorePort;
import com.blogs.identity.application.port.DomainEventPublisherPort;
import com.blogs.identity.domain.event.VerificationEmailRequestedEvent;
import com.blogs.identity.domain.model.Email;
import com.blogs.identity.domain.model.UserAccount;
import com.blogs.identity.domain.repository.UserAccountRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EmailVerificationUseCaseTest {

    @Mock private UserAccountRepository userAccountRepository;
    @Mock private ActionTokenStorePort actionTokenStorePort;
    @Mock private DomainEventPublisherPort eventPublisherPort;
    @Mock private SafeCacheService safeCacheService;

    @InjectMocks
    private EmailVerificationUseCase useCase;

    @Test
    void resendsVerificationEmailAndPublishesEvent() {
        UUID id = UUID.randomUUID();
        UserAccount user = UserAccount.registerMember(id, new Email("a@b.com"), "Alice", Instant.now());
        when(userAccountRepository.findById(id)).thenReturn(Optional.of(user));
        when(actionTokenStorePort.issueToken(eq("verify"), eq(id), eq(Duration.ofHours(24)))).thenReturn("tok-1");

        useCase.resendVerification(id);

        verify(eventPublisherPort).publish(any(VerificationEmailRequestedEvent.class));
    }

    @Test
    void throwsConflictWhenAlreadyVerified() {
        UUID id = UUID.randomUUID();
        UserAccount user = UserAccount.registerMember(id, new Email("a@b.com"), "Alice", Instant.now());
        user.markEmailVerified(Instant.now());
        when(userAccountRepository.findById(id)).thenReturn(Optional.of(user));

        assertThatThrownBy(() -> useCase.resendVerification(id)).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void verifiesEmailAndEvictsCache() {
        UUID id = UUID.randomUUID();
        UserAccount user = UserAccount.registerMember(id, new Email("a@b.com"), "Alice", Instant.now());
        when(actionTokenStorePort.consumeToken("verify", "tok-1")).thenReturn(Optional.of(id));
        when(userAccountRepository.findById(id)).thenReturn(Optional.of(user));

        useCase.verifyEmail("tok-1");

        assertThat(user.isEmailVerified()).isTrue();
        verify(userAccountRepository).save(user);
        verify(safeCacheService).evict("identity:profile:" + id);
    }

    @Test
    void rejectsInvalidVerificationToken() {
        when(actionTokenStorePort.consumeToken("verify", "bad")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> useCase.verifyEmail("bad")).isInstanceOf(IllegalArgumentException.class);
    }
}
