package com.blogs.identity.auth.application.usecase;

import com.blogs.identity.shared.application.command.LoginCommand;
import com.blogs.identity.shared.application.command.TokenResponse;
import com.blogs.identity.shared.application.port.IdentityProviderPort;
import com.blogs.identity.shared.domain.exception.InvalidCredentialsException;
import com.blogs.identity.shared.domain.model.AccountStatus;
import com.blogs.identity.shared.domain.model.Email;
import com.blogs.identity.shared.domain.model.Role;
import com.blogs.identity.shared.domain.model.UserAccount;
import com.blogs.identity.shared.domain.repository.AuditLogRepository;
import com.blogs.identity.shared.domain.repository.UserAccountRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthFacadeUseCaseTest {

    @Mock private IdentityProviderPort identityProviderPort;
    @Mock private UserAccountRepository userAccountRepository;
    @Mock private AuditLogRepository auditLogRepository;

    private final TokenResponse tokens = new TokenResponse("acc", "ref", 900, 86400, "Bearer");

    @Test
    void loginMemberDelegatesToIdentityProvider() {
        LoginMemberUseCase useCase = new LoginMemberUseCase(identityProviderPort, userAccountRepository);
        Email email = new Email("alice@example.com");
        UserAccount member = UserAccount.registerMember(UUID.randomUUID(), email, "Alice", Instant.now());
        member.markEmailVerified(Instant.now());
        when(userAccountRepository.findByEmail(email)).thenReturn(Optional.of(member));
        when(identityProviderPort.login(email, "Pass1234")).thenReturn(tokens);

        TokenResponse result = useCase.execute(new LoginCommand("alice@example.com", "Pass1234", "127.0.0.1", "JUnit"));

        assertThat(result.accessToken()).isEqualTo("acc");
    }

    @Test
    void loginMemberRejectsSuspendedAndUnverifiedAccounts() {
        LoginMemberUseCase useCase = new LoginMemberUseCase(identityProviderPort, userAccountRepository);
        Email email = new Email("alice@example.com");
        UserAccount unverified = UserAccount.registerMember(UUID.randomUUID(), email, "Alice", Instant.now());
        when(userAccountRepository.findByEmail(email)).thenReturn(Optional.of(unverified));
        assertThatThrownBy(() -> useCase.execute(new LoginCommand("alice@example.com", "Pass1234", "127.0.0.1", "JUnit")))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("verify");

        unverified.suspend(Instant.now());
        assertThatThrownBy(() -> useCase.execute(new LoginCommand("alice@example.com", "Pass1234", "127.0.0.1", "JUnit")))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("suspended");

        when(userAccountRepository.findByEmail(email)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> useCase.execute(new LoginCommand("alice@example.com", "Pass1234", "127.0.0.1", "JUnit")))
                .isInstanceOf(InvalidCredentialsException.class);
    }

    @Test
    void loginAdminSucceedsAndWritesAuditLog() {
        LoginAdminUseCase useCase = new LoginAdminUseCase(identityProviderPort, userAccountRepository, auditLogRepository);
        UUID id = UUID.randomUUID();
        Instant now = Instant.now();
        Email email = new Email("admin@blogs.local");
        UserAccount admin = new UserAccount(id, email, "Admin", Role.ADMIN,
                AccountStatus.ACTIVE, true, now, null, null, null, Map.of(), null, now, now);

        when(userAccountRepository.findByEmail(email)).thenReturn(Optional.of(admin));
        when(identityProviderPort.login(email, "Admin1234")).thenReturn(tokens);

        TokenResponse result = useCase.execute(new LoginCommand("admin@blogs.local", "Admin1234", "127.0.0.1", "JUnit"));

        assertThat(result).isEqualTo(tokens);
        verify(auditLogRepository).save(any());
    }

    @Test
    void loginAdminRejectsNonAdminAndWritesFailedAuditLog() {
        LoginAdminUseCase useCase = new LoginAdminUseCase(identityProviderPort, userAccountRepository, auditLogRepository);
        Email email = new Email("member@example.com");
        UserAccount member = UserAccount.registerMember(UUID.randomUUID(), email, "Member", Instant.now());
        when(userAccountRepository.findByEmail(email)).thenReturn(Optional.of(member));

        assertThatThrownBy(() -> useCase.execute(new LoginCommand("member@example.com", "Pass1234", "127.0.0.1", "JUnit")))
                .isInstanceOf(InvalidCredentialsException.class);
        verify(auditLogRepository).save(any());
    }

    @Test
    void loginAdminWritesFailedAuditLogOnWrongPassword() {
        LoginAdminUseCase useCase = new LoginAdminUseCase(identityProviderPort, userAccountRepository, auditLogRepository);
        UUID id = UUID.randomUUID();
        Instant now = Instant.now();
        Email email = new Email("admin@blogs.local");
        UserAccount admin = new UserAccount(id, email, "Admin", Role.ADMIN,
                AccountStatus.ACTIVE, true, now, null, null, null, Map.of(), null, now, now);

        when(userAccountRepository.findByEmail(email)).thenReturn(Optional.of(admin));
        when(identityProviderPort.login(email, "wrong")).thenThrow(new InvalidCredentialsException());

        assertThatThrownBy(() -> useCase.execute(new LoginCommand("admin@blogs.local", "wrong", "127.0.0.1", "JUnit")))
                .isInstanceOf(InvalidCredentialsException.class);
        verify(auditLogRepository).save(any());
    }

    @Test
    void refreshesTokenAndRejectsBlank() {
        RefreshTokenUseCase useCase = new RefreshTokenUseCase(identityProviderPort);
        when(identityProviderPort.refreshToken("ref-1")).thenReturn(tokens);
        assertThat(useCase.execute("ref-1")).isEqualTo(tokens);
        assertThatThrownBy(() -> useCase.execute("  ")).isInstanceOf(InvalidCredentialsException.class);
    }

    @Test
    void buildsOAuthUrlForAllowedProvidersAndRejectsOthers() {
        GetOAuthUrlUseCase useCase = new GetOAuthUrlUseCase(identityProviderPort);
        when(identityProviderPort.buildOAuthAuthorizeUrl("google", "http://localhost:3000/cb"))
                .thenReturn("http://keycloak/auth?kc_idp_hint=google");

        assertThat(useCase.execute("Google", "http://localhost:3000/cb"))
                .contains("kc_idp_hint=google");
        assertThatThrownBy(() -> useCase.execute("facebook", "http://localhost:3000/cb"))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
