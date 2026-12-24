package com.blogs.identity.admin.interfaces.rest;

import com.blogs.common.security.JwtDenylistFilter;
import com.blogs.common.security.KeycloakJwtAuthenticationConverter;
import com.blogs.identity.admin.application.usecase.ActivateUserUseCase;
import com.blogs.identity.admin.application.usecase.GetAdminUserUseCase;
import com.blogs.identity.admin.application.usecase.ListAdminUsersUseCase;
import com.blogs.identity.admin.application.usecase.ListAuditLogsUseCase;
import com.blogs.identity.admin.application.usecase.SuspendUserUseCase;
import com.blogs.identity.shared.application.query.AdminUserSummary;
import com.blogs.identity.shared.interfaces.exception.GlobalExceptionHandler;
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
    @MockitoBean private ListAdminUsersUseCase listAdminUsersUseCase;
    @MockitoBean private GetAdminUserUseCase getAdminUserUseCase;
    @MockitoBean private SuspendUserUseCase suspendUserUseCase;
    @MockitoBean private ActivateUserUseCase activateUserUseCase;
    @MockitoBean private ListAuditLogsUseCase listAuditLogsUseCase;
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
        when(listAdminUsersUseCase.execute(any(), any(), any(Integer.class), any(Integer.class))).thenReturn(List.of(summary));
        when(getAdminUserUseCase.execute(memberId)).thenReturn(summary);
        when(suspendUserUseCase.execute(any(), any(), any(), any())).thenReturn(summary);
        when(activateUserUseCase.execute(any(), any(), any(), any())).thenReturn(summary);
        when(listAuditLogsUseCase.execute(50)).thenReturn(List.of());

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
