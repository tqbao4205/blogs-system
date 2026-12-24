package com.blogs.identity.verification.application.usecase;

import com.blogs.common.redis.SafeCacheService;
import com.blogs.identity.shared.application.port.ActionTokenStorePort;
import com.blogs.identity.shared.application.port.DomainEventPublisherPort;
import com.blogs.identity.shared.domain.event.VerificationEmailRequestedEvent;
import com.blogs.identity.shared.domain.model.Email;
import com.blogs.identity.shared.domain.model.UserAccount;
import com.blogs.identity.shared.domain.repository.UserAccountRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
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

    @Test
    void resendsVerificationEmailAndPublishesEvent() {
        ResendVerificationUseCase useCase = new ResendVerificationUseCase(
                userAccountRepository, actionTokenStorePort, eventPublisherPort);
        UUID id = UUID.randomUUID();
        UserAccount user = UserAccount.registerMember(id, new Email("a@b.com"), "Alice", Instant.now());
        when(userAccountRepository.findById(id)).thenReturn(Optional.of(user));
        when(actionTokenStorePort.issueToken(eq("verify"), eq(id), eq(Duration.ofHours(24)))).thenReturn("tok-1");

        useCase.execute(id);

        verify(eventPublisherPort).publish(any(VerificationEmailRequestedEvent.class));
    }

    @Test
    void throwsConflictWhenAlreadyVerified() {
        ResendVerificationUseCase useCase = new ResendVerificationUseCase(
                userAccountRepository, actionTokenStorePort, eventPublisherPort);
        UUID id = UUID.randomUUID();
        UserAccount user = UserAccount.registerMember(id, new Email("a@b.com"), "Alice", Instant.now());
        user.markEmailVerified(Instant.now());
        when(userAccountRepository.findById(id)).thenReturn(Optional.of(user));

        assertThatThrownBy(() -> useCase.execute(id)).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void verifiesEmailAndEvictsCache() {
        VerifyEmailUseCase useCase = new VerifyEmailUseCase(
                userAccountRepository, actionTokenStorePort, safeCacheService);
        UUID id = UUID.randomUUID();
        UserAccount user = UserAccount.registerMember(id, new Email("a@b.com"), "Alice", Instant.now());
        when(actionTokenStorePort.consumeToken("verify", "tok-1")).thenReturn(Optional.of(id));
        when(userAccountRepository.findById(id)).thenReturn(Optional.of(user));

        useCase.execute("tok-1");

        assertThat(user.isEmailVerified()).isTrue();
        verify(userAccountRepository).save(user);
        verify(safeCacheService).evict("identity:profile:" + id);
    }

    @Test
    void rejectsInvalidVerificationToken() {
        VerifyEmailUseCase useCase = new VerifyEmailUseCase(
                userAccountRepository, actionTokenStorePort, safeCacheService);
        when(actionTokenStorePort.consumeToken("verify", "bad")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> useCase.execute("bad")).isInstanceOf(IllegalArgumentException.class);
    }
}
