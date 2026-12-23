package com.blogs.blog.posts;

import com.blogs.blog.posts.application.command.CreatePostCommand;
import com.blogs.blog.posts.application.command.SchedulePostCommand;
import com.blogs.blog.posts.application.command.UpdatePostCommand;
import com.blogs.blog.posts.application.query.PostDetailResult;
import com.blogs.blog.posts.application.query.PostRevisionResult;
import com.blogs.blog.posts.application.query.PostSummaryResult;
import com.blogs.blog.posts.application.usecase.*;
import com.blogs.blog.posts.domain.event.PostPublishedEvent;
import com.blogs.blog.posts.domain.model.Post;
import com.blogs.blog.posts.domain.model.PostRevision;
import com.blogs.blog.posts.domain.model.PostStatus;
import com.blogs.blog.posts.domain.repository.PostRepository;
import com.blogs.blog.posts.infrastructure.messaging.OutboxBlogEventPublisherAdapter;
import com.blogs.blog.posts.infrastructure.persistence.adapter.PostRepositoryAdapter;
import com.blogs.blog.posts.infrastructure.persistence.adapter.PostRevisionRepositoryAdapter;
import com.blogs.blog.posts.infrastructure.persistence.entity.PostJpaEntity;
import com.blogs.blog.posts.infrastructure.persistence.entity.PostRevisionJpaEntity;
import com.blogs.blog.posts.infrastructure.persistence.mapper.PostPersistenceMapper;
import com.blogs.blog.posts.infrastructure.persistence.repository.SpringDataPostRepository;
import com.blogs.blog.posts.infrastructure.persistence.repository.SpringDataPostRevisionRepository;
import com.blogs.blog.posts.infrastructure.scheduler.ScheduledPostPublisherJob;
import com.blogs.blog.posts.interfaces.rest.AdminPostController;
import com.blogs.blog.shared.interfaces.exception.GlobalExceptionHandler;
import com.blogs.common.outbox.OutboxService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class PostInfraAndControllerTest {

    @Mock private SpringDataPostRepository springDataPostRepository;
    @Mock private SpringDataPostRevisionRepository springDataPostRevisionRepository;
    @Mock private OutboxService outboxService;
    @Mock private PostRepository postRepository;
    @Mock private ListAdminPostsUseCase listAdminPostsUseCase;
    @Mock private CreatePostUseCase createPostUseCase;
    @Mock private UpdatePostUseCase updatePostUseCase;
    @Mock private GetAdminPostUseCase getAdminPostUseCase;
    @Mock private PublishPostUseCase publishPostUseCase;
    @Mock private SchedulePostUseCase schedulePostUseCase;
    @Mock private UnpublishPostUseCase unpublishPostUseCase;
    @Mock private TrashPostUseCase trashPostUseCase;
    @Mock private RestorePostUseCase restorePostUseCase;
    @Mock private HardDeletePostUseCase hardDeletePostUseCase;
    @Mock private PostRevisionUseCase postRevisionUseCase;

    private final Instant now = Instant.parse("2026-12-23T00:00:00Z");
    private final UUID authorId = UUID.randomUUID();

    @Test
    void mapperAndAdapters_shouldWork() {
        PostPersistenceMapper mapper = new PostPersistenceMapper();
        assertThat(mapper.toEntity(null)).isNull();
        assertThat(mapper.toDomain(null)).isNull();
        assertThat(mapper.toRevisionEntity(null)).isNull();
        assertThat(mapper.toRevisionDomain(null)).isNull();

        Post post = Post.createDraft(authorId, "Title", "title", "ex", "md", "<p>md</p>", null, false, null, null, null, Set.of(), now);
        PostJpaEntity entity = mapper.toEntity(post);
        PostRevision rev = PostRevision.snapshot(post, authorId, 1, now);
        PostRevisionJpaEntity revEntity = mapper.toRevisionEntity(rev);

        when(springDataPostRepository.save(any())).thenReturn(entity);
        when(springDataPostRepository.findById(post.getId())).thenReturn(Optional.of(entity));
        when(springDataPostRepository.findBySlug("title")).thenReturn(Optional.of(entity));
        when(springDataPostRepository.existsBySlug("title")).thenReturn(true);
        when(springDataPostRepository.existsBySlugAndIdNot("title", post.getId())).thenReturn(false);
        when(springDataPostRepository.findAllForAdmin(null, null, "", PageRequest.of(0, 10))).thenReturn(List.of(entity));
        when(springDataPostRepository.countForAdmin(null, null, "")).thenReturn(1L);
        when(springDataPostRepository.findDueScheduledPosts(now)).thenReturn(List.of(entity));

        PostRepositoryAdapter postAdapter = new PostRepositoryAdapter(springDataPostRepository, mapper);
        assertThat(postAdapter.save(post).getSlug()).isEqualTo("title");
        assertThat(postAdapter.findById(post.getId())).isPresent();
        assertThat(postAdapter.findBySlug("title")).isPresent();
        assertThat(postAdapter.existsBySlug("title")).isTrue();
        assertThat(postAdapter.existsBySlugAndIdNot("title", post.getId())).isFalse();
        assertThat(postAdapter.findAllForAdmin(null, null, null, 1, 10)).hasSize(1);
        assertThat(postAdapter.countForAdmin(null, null, null)).isEqualTo(1L);
        assertThat(postAdapter.findDueScheduledPosts(now)).hasSize(1);
        postAdapter.deleteById(post.getId());
        verify(springDataPostRepository).deleteById(post.getId());

        when(springDataPostRevisionRepository.save(any())).thenReturn(revEntity);
        when(springDataPostRevisionRepository.findByPostIdOrderByRevisionNumberDesc(post.getId())).thenReturn(List.of(revEntity));
        when(springDataPostRevisionRepository.findByIdAndPostId(rev.id(), post.getId())).thenReturn(Optional.of(revEntity));
        when(springDataPostRevisionRepository.findMaxRevisionNumber(post.getId())).thenReturn(1);

        PostRevisionRepositoryAdapter revAdapter = new PostRevisionRepositoryAdapter(springDataPostRevisionRepository, mapper);
        assertThat(revAdapter.save(rev).revisionNumber()).isEqualTo(1);
        assertThat(revAdapter.findByPostIdOrderByRevisionNumberDesc(post.getId())).hasSize(1);
        assertThat(revAdapter.findByIdAndPostId(rev.id(), post.getId())).isPresent();
        assertThat(revAdapter.findMaxRevisionNumber(post.getId())).isEqualTo(1);
    }

    @Test
    void outboxAndScheduler_shouldWork() {
        OutboxBlogEventPublisherAdapter outboxAdapter = new OutboxBlogEventPublisherAdapter(outboxService);
        PostPublishedEvent event = new PostPublishedEvent(UUID.randomUUID(), UUID.randomUUID(), authorId, "T", "t", "ex", now);
        outboxAdapter.publishPostPublished(event);
        verify(outboxService).saveEvent(event.eventId(), "POST", event.postId(), "POST_PUBLISHED", event, now);

        Post post = Post.createDraft(authorId, "Due", "due", null, "", "", null, false, null, null, null, Set.of(), now);
        when(postRepository.findDueScheduledPosts(any())).thenReturn(List.of(post));
        new ScheduledPostPublisherJob(postRepository, publishPostUseCase).publishDuePosts();
        verify(publishPostUseCase).execute(post.getId());
    }

    @Test
    void adminPostController_shouldHandleAllEndpoints() throws Exception {
        Post post = Post.createDraft(authorId, "Hello", "hello", null, "md", "<p>md</p>", null, false, null, null, null, Set.of(), now);
        PostDetailResult detail = PostDetailResult.from(post);
        PostSummaryResult summary = PostSummaryResult.from(post);
        PostRevisionResult rev = PostRevisionResult.from(PostRevision.snapshot(post, authorId, 1, now));
        Jwt jwt = Jwt.withTokenValue("tok").header("alg", "none").subject(authorId.toString()).build();

        AdminPostController controller = new AdminPostController(
                listAdminPostsUseCase, createPostUseCase, updatePostUseCase, getAdminPostUseCase,
                publishPostUseCase, schedulePostUseCase, unpublishPostUseCase, trashPostUseCase,
                restorePostUseCase, hardDeletePostUseCase, postRevisionUseCase
        );

        when(listAdminPostsUseCase.execute(null, null, "", 1, 20)).thenReturn(List.of(summary));
        when(getAdminPostUseCase.execute(post.getId())).thenReturn(detail);
        when(createPostUseCase.execute(any(CreatePostCommand.class))).thenReturn(detail);
        when(updatePostUseCase.execute(any(UpdatePostCommand.class))).thenReturn(detail);
        when(publishPostUseCase.execute(post.getId())).thenReturn(detail);
        when(schedulePostUseCase.execute(any(SchedulePostCommand.class))).thenReturn(detail);
        when(unpublishPostUseCase.execute(post.getId())).thenReturn(detail);
        when(trashPostUseCase.execute(post.getId())).thenReturn(detail);
        when(restorePostUseCase.execute(post.getId())).thenReturn(detail);
        when(postRevisionUseCase.listRevisions(post.getId())).thenReturn(List.of(rev));
        when(postRevisionUseCase.getRevision(post.getId(), rev.id())).thenReturn(rev);
        when(postRevisionUseCase.restoreRevision(post.getId(), rev.id(), authorId, "")).thenReturn(detail);

        MockMvc mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        mockMvc.perform(get("/api/v1/admin/posts")).andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/admin/posts/{id}", post.getId())).andExpect(status().isOk());
        mockMvc.perform(post("/api/v1/admin/posts/{id}/publish", post.getId())).andExpect(status().isOk());
        mockMvc.perform(post("/api/v1/admin/posts/{id}/schedule", post.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"scheduledAt\":\"2030-01-01T00:00:00Z\"}"))
                .andExpect(status().isOk());
        mockMvc.perform(post("/api/v1/admin/posts/{id}/unpublish", post.getId())).andExpect(status().isOk());
        mockMvc.perform(post("/api/v1/admin/posts/{id}/trash", post.getId())).andExpect(status().isOk());
        mockMvc.perform(post("/api/v1/admin/posts/{id}/restore", post.getId())).andExpect(status().isOk());
        mockMvc.perform(delete("/api/v1/admin/posts/{id}", post.getId())).andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/admin/posts/{id}/revisions", post.getId())).andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/admin/posts/{id}/revisions/{revId}", post.getId(), rev.id())).andExpect(status().isOk());

        // Direct call for @AuthenticationPrincipal Jwt methods
        assertThat(controller.createPost(jwt, new com.blogs.blog.posts.interfaces.rest.dto.CreatePostRequest(
                "Hello", "hello", null, "md", "<p>md</p>", null, false, null, null, null, Set.of()
        )).getStatusCode().value()).isEqualTo(201);
        assertThat(controller.updatePost(post.getId(), jwt, new com.blogs.blog.posts.interfaces.rest.dto.UpdatePostRequest(
                "Hello", "hello", null, "md", "<p>md</p>", null, false, null, null, null, Set.of()
        )).getStatusCode().value()).isEqualTo(200);
        assertThat(controller.restoreRevision(post.getId(), rev.id(), jwt, "").getStatusCode().value()).isEqualTo(200);
    }
}
