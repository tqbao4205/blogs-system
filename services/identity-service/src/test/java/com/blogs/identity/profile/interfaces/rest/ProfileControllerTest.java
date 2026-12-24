package com.blogs.identity.profile.interfaces.rest;

import com.blogs.common.security.JwtDenylistFilter;
import com.blogs.common.security.KeycloakJwtAuthenticationConverter;
import com.blogs.identity.profile.application.usecase.GetOrProvisionProfileUseCase;
import com.blogs.identity.profile.application.usecase.GetProfileUseCase;
import com.blogs.identity.profile.application.usecase.UpdateProfileUseCase;
import com.blogs.identity.shared.application.query.ProfileResult;
import com.blogs.identity.shared.domain.exception.UserNotFoundException;
import com.blogs.identity.shared.interfaces.exception.GlobalExceptionHandler;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProfileController.class)
@Import(GlobalExceptionHandler.class)
class ProfileControllerTest {

    @Autowired private MockMvc mockMvc;
    @MockitoBean private GetProfileUseCase getProfileUseCase;
    @MockitoBean private GetOrProvisionProfileUseCase getOrProvisionProfileUseCase;
    @MockitoBean private UpdateProfileUseCase updateProfileUseCase;
    @MockitoBean private KeycloakJwtAuthenticationConverter jwtAuthenticationConverter;
    @MockitoBean private JwtDenylistFilter jwtDenylistFilter;

    @BeforeEach
    void passThroughDenylistFilter() throws Exception {
        doAnswer(inv -> {
            ((FilterChain) inv.getArgument(2)).doFilter(inv.getArgument(0), inv.getArgument(1));
            return null;
        }).when(jwtDenylistFilter).doFilter(any(), any(), any());
    }

    @Test
    void getMyProfileReturns200() throws Exception {
        UUID userId = UUID.randomUUID();
        when(getProfileUseCase.execute(userId)).thenReturn(new ProfileResult(
                userId, "alice@example.com", "Alice", "member", true, "Bio", null, null, Map.of()
        ));

        mockMvc.perform(get("/api/v1/profile/me")
                        .with(jwt().jwt(j -> j.subject(userId.toString()))
                                .authorities(() -> "profile:write")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.displayName").value("Alice"));
    }

    @Test
    void getMyProfileReturns404WhenNotFound() throws Exception {
        UUID userId = UUID.randomUUID();
        when(getProfileUseCase.execute(userId)).thenThrow(new UserNotFoundException(userId.toString()));

        mockMvc.perform(get("/api/v1/profile/me")
                        .with(jwt().jwt(j -> j.subject(userId.toString()))
                                .authorities(() -> "profile:write")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void updateMyProfileMultipartReturns200() throws Exception {
        UUID userId = UUID.randomUUID();
        when(updateProfileUseCase.execute(any())).thenReturn(new ProfileResult(
                userId, "alice@example.com", "Alice Updated", "member", true, "New bio",
                "http://localhost:9000/blogs-media/avatars/a.png", null, Map.of()
        ));

        MockMultipartFile displayName = new MockMultipartFile("displayName", "", "text/plain", "Alice Updated".getBytes());
        MockMultipartFile bio = new MockMultipartFile("bio", "", "text/plain", "New bio".getBytes());
        MockMultipartFile avatar = new MockMultipartFile("avatar", "a.png", "image/png", new byte[]{1, 2, 3});

        mockMvc.perform(multipart("/api/v1/profile/me")
                        .file(displayName)
                        .file(bio)
                        .file(avatar)
                        .with(req -> {
                            req.setMethod("PUT");
                            return req;
                        })
                        .with(csrf())
                        .with(jwt().jwt(j -> j.subject(userId.toString()))
                                .authorities(() -> "profile:write")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.displayName").value("Alice Updated"));
    }
}
