package com.blogs.identity.integration;

import com.blogs.identity.auth.application.usecase.LogoutUseCase;
import com.blogs.identity.profile.application.usecase.GetProfileUseCase;
import com.blogs.identity.profile.application.usecase.UpdateProfileUseCase;
import com.blogs.identity.shared.application.command.LogoutCommand;
import com.blogs.identity.shared.application.command.UpdateProfileCommand;
import com.blogs.identity.shared.application.port.ActionTokenStorePort;
import com.blogs.identity.shared.application.query.ProfileResult;
import com.blogs.identity.shared.domain.model.Email;
import com.blogs.identity.shared.domain.model.UserAccount;
import com.blogs.identity.shared.domain.repository.UserAccountRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.oauth2.jwt.Jwt;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration Test kiểm chứng Redis thật: ActionToken one-time use,
 * Profile cache + eviction, và JWT denylist qua JwtDenylistFilter.
 */
class IdentityRedisIT extends AbstractIdentityIntegrationTest {

    @Autowired
    private ActionTokenStorePort actionTokenStorePort;

    @Autowired
    private UserAccountRepository userAccountRepository;

    @Autowired
    private GetProfileUseCase getProfileUseCase;

    @Autowired
    private UpdateProfileUseCase updateProfileUseCase;

    @Autowired
    private LogoutUseCase logoutUseCase;

    @Test
    void actionTokenIsOneTimeUseAndPurposeScoped() {
        UUID userId = UUID.randomUUID();
        String token = actionTokenStorePort.issueToken("verify", userId, Duration.ofMinutes(5));

        assertThat(actionTokenStorePort.consumeToken("reset", token)).isEmpty();
        assertThat(actionTokenStorePort.consumeToken("verify", token)).contains(userId);
        // Dùng lại lần 2 phải trả về rỗng
        assertThat(actionTokenStorePort.consumeToken("verify", token)).isEmpty();
    }

    @Test
    void profileCacheIsPopulatedOnReadAndEvictedOnUpdate() {
        UUID userId = UUID.randomUUID();
        UserAccount user = UserAccount.registerMember(userId, new Email("cache@blogs.local"), "Old Name", Instant.now());
        userAccountRepository.save(user);

        ProfileResult first = getProfileUseCase.execute(userId);
        assertThat(first.displayName()).isEqualTo("Old Name");
        assertThat(redisTemplate.hasKey("blogs:identity:profile:" + userId)).isTrue();

        updateProfileUseCase.execute(new UpdateProfileCommand(userId, "New Name", "Bio", null, null, 0, null));
        assertThat(redisTemplate.hasKey("blogs:identity:profile:" + userId)).isFalse();

        ProfileResult afterUpdate = getProfileUseCase.execute(userId);
        assertThat(afterUpdate.displayName()).isEqualTo("New Name");
    }

    @Test
    void revokedJwtIsRejectedWith401ByDenylistFilter() throws Exception {
        UUID userId = UUID.randomUUID();
        String jti = "revoked-jti-" + UUID.randomUUID();
        String rawToken = "mock-jwt-token";

        Jwt decoded = Jwt.withTokenValue(rawToken)
                .header("alg", "RS256")
                .subject(userId.toString())
                .jti(jti)
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(300))
                .claim("realm_access", Map.of("roles", List.of("member", "profile:write")))
                .build();
        when(jwtDecoder.decode(rawToken)).thenReturn(decoded);

        logoutUseCase.execute(new LogoutCommand(userId, jti, Duration.ofMinutes(5), false));

        mockMvc.perform(get("/api/v1/profile/me")
                        .header("Authorization", "Bearer " + rawToken))
                .andExpect(status().isUnauthorized());
    }
}
