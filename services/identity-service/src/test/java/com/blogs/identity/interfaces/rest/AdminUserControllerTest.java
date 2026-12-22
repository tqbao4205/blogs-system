package com.blogs.identity.interfaces.rest;

import com.blogs.common.security.JwtDenylistFilter;
import com.blogs.common.security.KeycloakJwtAuthenticationConverter;
import com.blogs.identity.application.query.AdminUserSummary;
import com.blogs.identity.application.usecase.AdminUserUseCase;
import com.blogs.identity.interfaces.exception.GlobalExceptionHandler;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AdminUserController.class)
@Import(GlobalExceptionHandler.class)
class AdminUserControllerTest {

    @Autowired private MockMvc mockMvc;
    @MockitoBean private AdminUserUseCase adminUserUseCase;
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
    void listsGetsSuspendsAndActivatesUsers() throws Exception {
        UUID adminId = UUID.randomUUID();
        UUID memberId = UUID.randomUUID();
        AdminUserSummary summary = new AdminUserSummary(
                memberId, "m@b.com", "Member", "member", "active", true, null, Instant.now()
        );
        when(adminUserUseCase.listUsers(any(), any(), any(Integer.class), any(Integer.class))).thenReturn(List.of(summary));
        when(adminUserUseCase.getUser(memberId)).thenReturn(summary);
        when(adminUserUseCase.suspendUser(any(), any(), any(), any())).thenReturn(summary);
        when(adminUserUseCase.activateUser(any(), any(), any(), any())).thenReturn(summary);
        when(adminUserUseCase.getRecentAuditLogs(50)).thenReturn(List.of());

        var adminJwt = jwt().jwt(j -> j.subject(adminId.toString())).authorities(() -> "user:manage");

        mockMvc.perform(get("/api/v1/admin/users").with(adminJwt))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
        mockMvc.perform(get("/api/v1/admin/users/" + memberId).with(adminJwt))
                .andExpect(status().isOk());
        mockMvc.perform(post("/api/v1/admin/users/" + memberId + "/suspend").with(csrf()).with(adminJwt))
                .andExpect(status().isOk());
        mockMvc.perform(post("/api/v1/admin/users/" + memberId + "/activate").with(csrf()).with(adminJwt))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/admin/audit-logs").with(adminJwt))
                .andExpect(status().isOk());
    }
}
