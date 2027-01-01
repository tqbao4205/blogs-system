package com.blogs.blog.integration;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.util.List;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration Test cho Tags (kèm Redis cache & eviction) và Static Pages trên PostgreSQL + Redis thật.
 */
class BlogTagsAndPagesIT extends AbstractBlogIntegrationTest {

    @Test
    void tagsAreCachedInRedisAndEvictedOnUpdate() throws Exception {
        String adminToken = stubJwt(UUID.randomUUID(), List.of("admin", "tag:write"));

        String createdBody = mockMvc.perform(post("/api/v1/admin/tags")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Spring Boot\",\"description\":\"Java framework\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.slug").value("spring-boot"))
                .andReturn().getResponse().getContentAsString();
        String tagId = com.jayway.jsonpath.JsonPath.read(createdBody, "$.data.id");

        // Đọc public tag theo slug -> nạp vào Redis cache
        mockMvc.perform(get("/api/v1/tags/spring-boot"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name").value("Spring Boot"));
        org.assertj.core.api.Assertions.assertThat(redisTemplate.hasKey("blogs:blog:tags:slug:spring-boot")).isTrue();

        // Cập nhật tag -> evict cache cũ và trả tên mới
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put("/api/v1/admin/tags/" + tagId)
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Spring Boot 3\",\"slug\":\"spring-boot\",\"description\":\"Updated\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name").value("Spring Boot 3"));

        org.assertj.core.api.Assertions.assertThat(redisTemplate.hasKey("blogs:blog:tags:slug:spring-boot")).isFalse();
        mockMvc.perform(get("/api/v1/tags/spring-boot"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name").value("Spring Boot 3"));
    }

    @Test
    void publicPagesReturnOnlyPublishedAndAdminCanHardDelete() throws Exception {
        String adminToken = stubJwt(UUID.randomUUID(), List.of("admin", "page:write"));

        // Tạo 2 pages (cả 2 ban đầu ở trạng thái DRAFT)
        String body1 = mockMvc.perform(post("/api/v1/admin/pages")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"About Us\",\"contentHtml\":\"<p>Hello</p>\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String page1Id = com.jayway.jsonpath.JsonPath.read(body1, "$.data.id");

        mockMvc.perform(post("/api/v1/admin/pages")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Secret Draft\",\"contentHtml\":\"<p>Draft</p>\"}"))
                .andExpect(status().isCreated());

        // Publish page 1
        mockMvc.perform(post("/api/v1/admin/pages/" + page1Id + "/publish")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk());

        // Public API chỉ trả về page 1
        mockMvc.perform(get("/api/v1/pages"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].slug").value("about-us"));

        // Xóa vĩnh viễn page 1 -> GET public trả 404
        mockMvc.perform(delete("/api/v1/admin/pages/" + page1Id)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/pages/about-us"))
                .andExpect(status().isNotFound());
    }
}
