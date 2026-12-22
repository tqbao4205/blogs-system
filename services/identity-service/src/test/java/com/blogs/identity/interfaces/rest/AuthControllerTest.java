package com.blogs.identity.interfaces.rest;

import com.blogs.common.security.JwtDenylistFilter;
import com.blogs.common.security.KeycloakJwtAuthenticationConverter;
import com.blogs.identity.application.command.RegisterMemberResult;
import com.blogs.identity.application.command.TokenResponse;
import com.blogs.identity.application.usecase.AuthFacadeUseCase;
import com.blogs.identity.application.usecase.ChangePasswordUseCase;
import com.blogs.identity.application.usecase.EmailVerificationUseCase;
import com.blogs.identity.application.usecase.LogoutUseCase;
import com.blogs.identity.application.usecase.PasswordResetUseCase;
import com.blogs.identity.application.usecase.RegisterMemberUseCase;
import com.blogs.identity.domain.exception.InvalidCredentialsException;
import com.blogs.identity.domain.exception.UserAlreadyExistsException;
import com.blogs.identity.interfaces.exception.GlobalExceptionHandler;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
@Import(GlobalExceptionHandler.class)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RegisterMemberUseCase registerMemberUseCase;
    @MockitoBean
    private AuthFacadeUseCase authFacadeUseCase;
    @MockitoBean
    private EmailVerificationUseCase emailVerificationUseCase;
    @MockitoBean
    private PasswordResetUseCase passwordResetUseCase;
    @MockitoBean
    private LogoutUseCase logoutUseCase;
    @MockitoBean
    private ChangePasswordUseCase changePasswordUseCase;
    @MockitoBean
    private KeycloakJwtAuthenticationConverter jwtAuthenticationConverter;
    @MockitoBean
    private JwtDenylistFilter jwtDenylistFilter;

    @BeforeEach
    void passThroughDenylistFilter() throws Exception {
        doAnswer(inv -> {
            ((FilterChain) inv.getArgument(2)).doFilter(inv.getArgument(0), inv.getArgument(1));
            return null;
        }).when(jwtDenylistFilter).doFilter(any(), any(), any());
    }

    @Test
    void registerReturns201WithApiResponse() throws Exception {
        UUID userId = UUID.randomUUID();
        when(registerMemberUseCase.execute(any()))
                .thenReturn(new RegisterMemberResult(userId, "alice@example.com", "Alice", "member", false));

        mockMvc.perform(post("/api/v1/auth/register")
                        .with(csrf())
                        .with(jwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"displayName\":\"Alice\",\"email\":\"alice@example.com\",\"password\":\"Pass1234\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.status").value(201))
                .andExpect(jsonPath("$.data.email").value("alice@example.com"));
    }

    @Test
    void registerReturns400OnInvalidPayload() throws Exception {
        mockMvc.perform(post("/api/v1/auth/register")
                        .with(csrf())
                        .with(jwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"displayName\":\"A\",\"email\":\"not-email\",\"password\":\"123\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void registerReturns409WhenEmailExists() throws Exception {
        when(registerMemberUseCase.execute(any()))
                .thenThrow(new UserAlreadyExistsException("alice@example.com"));

        mockMvc.perform(post("/api/v1/auth/register")
                        .with(csrf())
                        .with(jwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"displayName\":\"Alice\",\"email\":\"alice@example.com\",\"password\":\"Pass1234\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void logoutReturns200() throws Exception {
        UUID userId = UUID.randomUUID();
        mockMvc.perform(post("/api/v1/auth/logout")
                        .with(csrf())
                        .with(jwt().jwt(j -> j
                                .subject(userId.toString())
                                .jti("jti-1")
                                .expiresAt(Instant.now().plusSeconds(300))))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"allDevices\":true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        verify(logoutUseCase).execute(any());
    }

    @Test
    void changePasswordReturns200() throws Exception {
        UUID userId = UUID.randomUUID();
        mockMvc.perform(post("/api/v1/auth/change-password")
                        .with(csrf())
                        .with(jwt().jwt(j -> j.subject(userId.toString())))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"newPassword\":\"NewPass123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        verify(changePasswordUseCase).execute(any());
    }

    @Test
    void loginReturns200WithTokens() throws Exception {
        when(authFacadeUseCase.loginMember(any()))
                .thenReturn(new TokenResponse("acc", "ref", 900, 86400, "Bearer"));

        mockMvc.perform(post("/api/v1/auth/login")
                        .with(csrf())
                        .with(jwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"alice@example.com\",\"password\":\"Pass1234\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.accessToken").value("acc"));
    }

    @Test
    void loginAdminReturns401OnInvalidCredentials() throws Exception {
        when(authFacadeUseCase.loginAdmin(any())).thenThrow(new InvalidCredentialsException());

        mockMvc.perform(post("/api/v1/auth/admin/login")
                        .with(csrf())
                        .with(jwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"admin@blogs.local\",\"password\":\"wrong\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    void oauthAuthorizeUrlReturns200() throws Exception {
        when(authFacadeUseCase.getOAuthUrl("google", "http://localhost:3000/cb"))
                .thenReturn("http://localhost:8080/auth?kc_idp_hint=google");

        mockMvc.perform(get("/api/v1/auth/oauth/google")
                        .param("redirectUri", "http://localhost:3000/cb")
                        .with(jwt()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.authorizationUrl").value("http://localhost:8080/auth?kc_idp_hint=google"));
    }

    @Test
    void emailVerificationAndPasswordResetEndpointsWork() throws Exception {
        UUID userId = UUID.randomUUID();
        mockMvc.perform(post("/api/v1/auth/resend-verification")
                        .with(csrf())
                        .with(jwt().jwt(j -> j.subject(userId.toString()))))
                .andExpect(status().isAccepted());

        mockMvc.perform(post("/api/v1/auth/verify-email")
                        .with(csrf())
                        .with(jwt())
                        .param("token", "tok-1"))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/auth/forgot-password")
                        .with(csrf())
                        .with(jwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"alice@example.com\"}"))
                .andExpect(status().isAccepted());

        mockMvc.perform(post("/api/v1/auth/reset-password")
                        .with(csrf())
                        .with(jwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"token\":\"rst-1\",\"newPassword\":\"NewPass123\"}"))
                .andExpect(status().isOk());

        verify(emailVerificationUseCase).resendVerification(userId);
        verify(emailVerificationUseCase).verifyEmail("tok-1");
        verify(passwordResetUseCase).requestPasswordReset(any(), any(), any());
        verify(passwordResetUseCase).resetPassword(any(), any(), any(), any());
    }
}
