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
import com.blogs.identity.shared.domain.model.UserAccount;
import com.blogs.identity.shared.domain.repository.UserAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RegisterMemberUseCase {

    private final UserAccountRepository userAccountRepository;
    private final IdentityProviderPort identityProviderPort;
    private final ActionTokenStorePort actionTokenStorePort;
    private final DomainEventPublisherPort eventPublisherPort;

    @Transactional
    public RegisterMemberResult execute(RegisterMemberCommand command) {
        Email email = new Email(command.email());

        if (userAccountRepository.existsByEmail(email) || identityProviderPort.existsByEmail(email)) {
            throw new UserAlreadyExistsException(email.value());
        }

        UUID keycloakUserId = identityProviderPort.createUser(
                email,
                command.displayName(),
                command.password(),
                Role.MEMBER
        );

        Instant now = Instant.now();
        UserAccount user = UserAccount.registerMember(keycloakUserId, email, command.displayName(), now);
        userAccountRepository.save(user);

        eventPublisherPort.publish(new UserRegisteredEvent(
                UUID.randomUUID(),
                user.getId(),
                user.getEmail().value(),
                user.getDisplayName(),
                user.getRole().toKeycloakRole(),
                now
        ));

        String verifyToken = actionTokenStorePort.issueToken("verify", user.getId(), Duration.ofHours(24));
        eventPublisherPort.publish(new VerificationEmailRequestedEvent(
                UUID.randomUUID(),
                user.getId(),
                user.getEmail().value(),
                user.getDisplayName(),
                verifyToken,
                now
        ));

        return new RegisterMemberResult(
                user.getId(),
                user.getEmail().value(),
                user.getDisplayName(),
                user.getRole().toKeycloakRole(),
                user.isEmailVerified()
        );
    }
}
