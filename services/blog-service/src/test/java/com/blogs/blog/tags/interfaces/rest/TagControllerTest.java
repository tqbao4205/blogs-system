package com.blogs.blog.tags.interfaces.rest;

import com.blogs.blog.tags.application.command.CreateTagCommand;
import com.blogs.blog.tags.application.command.UpdateTagCommand;
import com.blogs.blog.tags.application.query.TagResult;
import com.blogs.blog.tags.application.usecase.CreateTagUseCase;
import com.blogs.blog.tags.application.usecase.DeleteTagUseCase;
import com.blogs.blog.tags.application.usecase.GetPublicTagsUseCase;
import com.blogs.blog.tags.application.usecase.ListAdminTagsUseCase;
import com.blogs.blog.tags.application.usecase.UpdateTagUseCase;
import com.blogs.blog.tags.domain.exception.TagAlreadyExistsException;
import com.blogs.blog.tags.domain.exception.TagNotFoundException;
import com.blogs.blog.shared.interfaces.exception.GlobalExceptionHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class TagControllerTest {

    @Mock
    private ListAdminTagsUseCase listAdminTagsUseCase;
    @Mock
    private CreateTagUseCase createTagUseCase;
    @Mock
    private UpdateTagUseCase updateTagUseCase;
    @Mock
    private DeleteTagUseCase deleteTagUseCase;
    @Mock
    private GetPublicTagsUseCase getPublicTagsUseCase;

    private MockMvc mockMvc;

    private final Instant now = Instant.parse("2026-12-23T00:00:00Z");

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(
                        new AdminTagController(listAdminTagsUseCase, createTagUseCase, updateTagUseCase, deleteTagUseCase),
                        new PublicTagController(getPublicTagsUseCase)
                )
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void adminEndpoints_shouldHandleCrudAndErrors() throws Exception {
        UUID id = UUID.randomUUID();
        TagResult tag = new TagResult(id, "Java", "java", "Backend", 2L, now, now);

        when(listAdminTagsUseCase.execute("", "name_asc", 1, 50)).thenReturn(List.of(tag));
        when(createTagUseCase.execute(any(CreateTagCommand.class))).thenReturn(tag);
        when(updateTagUseCase.execute(any(UpdateTagCommand.class))).thenReturn(tag);

        mockMvc.perform(get("/api/v1/admin/tags"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].slug").value("java"));

        mockMvc.perform(post("/api/v1/admin/tags")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Java\",\"slug\":\"java\",\"description\":\"Backend\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.name").value("Java"));

        mockMvc.perform(put("/api/v1/admin/tags/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Java\",\"slug\":\"java\",\"description\":\"Backend\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(id.toString()));

        mockMvc.perform(delete("/api/v1/admin/tags/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        when(createTagUseCase.execute(any(CreateTagCommand.class)))
                .thenThrow(new TagAlreadyExistsException("Tag slug already exists: java"));
        mockMvc.perform(post("/api/v1/admin/tags")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Java\",\"slug\":\"java\"}"))
                .andExpect(status().isConflict());

        doThrow(new TagNotFoundException(id.toString())).when(deleteTagUseCase).execute(id);
        mockMvc.perform(delete("/api/v1/admin/tags/{id}", id))
                .andExpect(status().isNotFound());
    }

    @Test
    void publicEndpoints_shouldReturnTagsAnd404() throws Exception {
        TagResult tag = new TagResult(UUID.randomUUID(), "Tech", "tech", null, 1L, now, now);
        when(getPublicTagsUseCase.listAll()).thenReturn(List.of(tag));
        when(getPublicTagsUseCase.getBySlug("tech")).thenReturn(tag);
        when(getPublicTagsUseCase.getBySlug("missing")).thenThrow(new TagNotFoundException("missing"));

        mockMvc.perform(get("/api/v1/tags"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].slug").value("tech"));

        mockMvc.perform(get("/api/v1/tags/tech"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name").value("Tech"));

        mockMvc.perform(get("/api/v1/tags/missing"))
                .andExpect(status().isNotFound());
    }
}
