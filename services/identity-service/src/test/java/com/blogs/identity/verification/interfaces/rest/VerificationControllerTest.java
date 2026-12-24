package com.blogs.identity.verification.interfaces.rest;

import com.blogs.common.security.JwtDenylistFilter;
import com.blogs.common.security.KeycloakJwtAuthenticationConverter;
import com.blogs.identity.shared.interfaces.exception.GlobalExceptionHandler;
import com.blogs.identity.verification.application.usecase.ResendVerificationUseCase;
import com.blogs.identity.verification.application.usecase.VerifyEmailUseCase;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(VerificationController.class)
@Import(GlobalExceptionHandler.class)
class VerificationControllerTest {

    @Autowired private MockMvc mockMvc;
    @MockitoBean private ResendVerificationUseCase resendVerificationUseCase;
    @MockitoBean private VerifyEmailUseCase verifyEmailUseCase;
    @MockitoBean private KeycloakJwtAuthenticationConverter jwtAuthenticationConverter;
    @MockitoBean private JwtDenylistFilter jwtDenylistFilter;

    @BeforeEach
    void passThrough() throws Exception {
        doAnswer(inv -> {
            ((FilterChain) inv.getArgument(2)).doFilter(inv.getArgument(0), inv.getArgument(1));
            return null;
        }).when(jwtDenylistFilter).doFilter(any(), any(), any());
    }

    @Test
    void resendAndVerifyEmailEndpointsWork() throws Exception {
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

        verify(resendVerificationUseCase).execute(userId);
        verify(verifyEmailUseCase).execute("tok-1");
    }
}
