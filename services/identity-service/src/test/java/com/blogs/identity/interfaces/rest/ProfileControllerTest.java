package com.blogs.identity.interfaces.rest;

import com.blogs.common.security.JwtDenylistFilter;
import com.blogs.common.security.KeycloakJwtAuthenticationConverter;
import com.blogs.identity.application.query.ProfileResult;
import com.blogs.identity.application.usecase.ProfileUseCase;
import com.blogs.identity.domain.exception.UserNotFoundException;
import com.blogs.identity.interfaces.exception.GlobalExceptionHandler;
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

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProfileUseCase profileUseCase;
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
    void getMyProfileReturns200() throws Exception {
        UUID userId = UUID.randomUUID();
        when(profileUseCase.getProfile(userId)).thenReturn(new ProfileResult(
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
        when(profileUseCase.getProfile(userId)).thenThrow(new UserNotFoundException(userId.toString()));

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
        when(profileUseCase.updateProfile(any())).thenReturn(new ProfileResult(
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
