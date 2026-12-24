package com.blogs.identity.auth.application.usecase;

import com.blogs.identity.shared.application.command.RegisterMemberCommand;
import com.blogs.identity.shared.application.command.RegisterMemberResult;
import com.blogs.identity.shared.application.port.ActionTokenStorePort;
import com.blogs.identity.shared.application.port.DomainEventPublisherPort;
import com.blogs.identity.shared.application.port.IdentityProviderPort;
import com.blogs.identity.shared.domain.event.UserRegisteredEvent;
import com.blogs.identity.shared.domain.event.VerificationEmailRequestedEvent;
import com.blogs.identity.shared.domain.exception.UserAlreadyExistsException;
import com.blogs.identity.shared.domain.model.Email;
import com.blogs.identity.shared.domain.model.Role;
import com.blogs.identity.shared.domain.repository.UserAccountRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RegisterMemberUseCaseTest {

    @Mock
    private UserAccountRepository userAccountRepository;
    @Mock
    private IdentityProviderPort identityProviderPort;
    @Mock
    private ActionTokenStorePort actionTokenStorePort;
    @Mock
    private DomainEventPublisherPort eventPublisherPort;

    @InjectMocks
    private RegisterMemberUseCase useCase;

    @Test
    void registersMemberAndPublishesEvent() {
        UUID keycloakId = UUID.randomUUID();
        Email email = new Email("alice@example.com");
        when(userAccountRepository.existsByEmail(email)).thenReturn(false);
        when(identityProviderPort.existsByEmail(email)).thenReturn(false);
        when(identityProviderPort.createUser(email, "Alice", "Pass1234", Role.MEMBER)).thenReturn(keycloakId);
        when(actionTokenStorePort.issueToken(any(), any(), any())).thenReturn("verify-tok");

        RegisterMemberResult result = useCase.execute(new RegisterMemberCommand("Alice", "alice@example.com", "Pass1234"));

        assertThat(result.userId()).isEqualTo(keycloakId);
        assertThat(result.role()).isEqualTo("member");
        verify(userAccountRepository).save(any());
        verify(eventPublisherPort).publish(any(UserRegisteredEvent.class));
        verify(eventPublisherPort).publish(any(VerificationEmailRequestedEvent.class));
    }

    @Test
    void throwsWhenEmailAlreadyExistsInDb() {
        when(userAccountRepository.existsByEmail(new Email("alice@example.com"))).thenReturn(true);

        assertThatThrownBy(() -> useCase.execute(new RegisterMemberCommand("Alice", "alice@example.com", "Pass1234")))
                .isInstanceOf(UserAlreadyExistsException.class);
    }
}
