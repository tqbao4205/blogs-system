package com.blogs.identity.password.interfaces.rest;

import com.blogs.common.security.JwtDenylistFilter;
import com.blogs.common.security.KeycloakJwtAuthenticationConverter;
import com.blogs.identity.password.application.usecase.ChangePasswordUseCase;
import com.blogs.identity.password.application.usecase.ForgotPasswordUseCase;
import com.blogs.identity.password.application.usecase.ResetPasswordUseCase;
import com.blogs.identity.shared.interfaces.exception.GlobalExceptionHandler;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PasswordController.class)
@Import(GlobalExceptionHandler.class)
class PasswordControllerTest {

    @Autowired private MockMvc mockMvc;
    @MockitoBean private ForgotPasswordUseCase forgotPasswordUseCase;
    @MockitoBean private ResetPasswordUseCase resetPasswordUseCase;
    @MockitoBean private ChangePasswordUseCase changePasswordUseCase;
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
    void forgotResetAndChangePasswordEndpointsWork() throws Exception {
        UUID userId = UUID.randomUUID();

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

        mockMvc.perform(post("/api/v1/auth/change-password")
                        .with(csrf())
                        .with(jwt().jwt(j -> j.subject(userId.toString())))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"newPassword\":\"NewPass123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        verify(forgotPasswordUseCase).execute(any(), any(), any());
        verify(resetPasswordUseCase).execute(any(), any(), any(), any());
        verify(changePasswordUseCase).execute(any());
    }
}
