package com.blogs.identity.integration;

import com.blogs.identity.shared.domain.model.AccountStatus;
import com.blogs.identity.shared.domain.model.Email;
import com.blogs.identity.shared.domain.model.Role;
import com.blogs.identity.shared.domain.model.UserAccount;
import com.blogs.identity.shared.domain.repository.UserAccountRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.Jwt;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration Test kiểm chứng SecurityConfig + RBAC thật (401 / 403 / 200)
 * và phân biệt public vs protected endpoints.
 */
class IdentitySecurityIT extends AbstractIdentityIntegrationTest {

    @Autowired
    private UserAccountRepository userAccountRepository;

    private String stubJwt(UUID userId, String email, String name, List<String> authorities) {
        String token = "tok-" + UUID.randomUUID();
        Jwt jwt = Jwt.withTokenValue(token)
                .header("alg", "RS256")
                .subject(userId.toString())
                .jti("jti-" + UUID.randomUUID())
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(300))
                .claim("email", email)
                .claim("name", name)
                .claim("email_verified", true)
                .claim("realm_access", Map.of("roles", authorities))
                .build();
        when(jwtDecoder.decode(token)).thenReturn(jwt);
        return token;
    }

    @Test
    void publicAuthorAndForgotPasswordEndpointsWorkWithoutToken() throws Exception {
        Instant now = Instant.now();
        UserAccount admin = new UserAccount(UUID.randomUUID(), new Email("author@blogs.local"), "Author One",
                Role.ADMIN, AccountStatus.ACTIVE, true, now, "Bio", "http://img/a.png", "author-one", Map.of(), null, now, now);
        userAccountRepository.save(admin);

        mockMvc.perform(get("/api/v1/authors/author-one"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.displayName").value("Author One"));

        mockMvc.perform(post("/api/v1/authors/batch")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("[\"" + admin.getId() + "\"]"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data['" + admin.getId() + "'].displayName").value("Author One"));

        mockMvc.perform(post("/api/v1/auth/forgot-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"nobody@blogs.local\"}"))
                .andExpect(status().isAccepted());
    }

    @Test
    void profileEndpointEnforcesAuthenticationAndAuthorityAndProvisionsUser() throws Exception {
        mockMvc.perform(get("/api/v1/profile/me"))
                .andExpect(status().isUnauthorized());

        String noPermToken = stubJwt(UUID.randomUUID(), "noperm@blogs.local", "NoPerm", List.of("member"));
        mockMvc.perform(get("/api/v1/profile/me")
                        .header("Authorization", "Bearer " + noPermToken))
                .andExpect(status().isForbidden());

        UUID newUserId = UUID.randomUUID();
        String validToken = stubJwt(newUserId, "jit@blogs.local", "JIT User", List.of("member", "profile:write"));
        mockMvc.perform(get("/api/v1/profile/me")
                        .header("Authorization", "Bearer " + validToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.userId").value(newUserId.toString()))
                .andExpect(jsonPath("$.data.displayName").value("JIT User"));
    }

    @Test
    void adminEndpointsRequireUserManageAuthority() throws Exception {
        String memberToken = stubJwt(UUID.randomUUID(), "m@blogs.local", "Member", List.of("member", "profile:write"));
        mockMvc.perform(get("/api/v1/admin/users")
                        .header("Authorization", "Bearer " + memberToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/admin/audit-logs")
                        .header("Authorization", "Bearer " + memberToken))
                .andExpect(status().isForbidden());

        String adminToken = stubJwt(UUID.randomUUID(), "a@blogs.local", "Admin", List.of("admin", "user:manage"));
        mockMvc.perform(get("/api/v1/admin/users")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/admin/audit-logs")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk());
    }
}
