package com.blogs.blog.integration;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration Test kiểm chứng SecurityConfig + RBAC thật trên blog-service (401 / 403 / 200).
 */
class BlogSecurityIT extends AbstractBlogIntegrationTest {

    @Test
    void publicEndpointsWorkWithoutTokenAndAdminEndpointsRequireAuth() throws Exception {
        mockMvc.perform(get("/api/v1/posts")).andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/tags")).andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/pages")).andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/admin/posts")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/v1/admin/tags")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/v1/admin/pages")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/v1/admin/media")).andExpect(status().isUnauthorized());
    }

    @Test
    void adminEndpointsEnforceSpecificWriteAuthorities() throws Exception {
        String memberToken = stubJwt(UUID.randomUUID(), List.of("member", "profile:write"));
        mockMvc.perform(get("/api/v1/admin/posts").header("Authorization", "Bearer " + memberToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/admin/tags").header("Authorization", "Bearer " + memberToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/admin/pages").header("Authorization", "Bearer " + memberToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/admin/media").header("Authorization", "Bearer " + memberToken))
                .andExpect(status().isForbidden());

        String adminToken = stubJwt(UUID.randomUUID(), List.of("admin", "post:write", "tag:write", "page:write", "media:write"));
        mockMvc.perform(get("/api/v1/admin/posts").header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/admin/tags").header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/admin/pages").header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/admin/media").header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk());
    }
}
