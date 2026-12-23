package com.blogs.blog.posts.application.usecase;

import com.blogs.blog.posts.application.command.CreatePostCommand;
import com.blogs.blog.posts.application.command.SchedulePostCommand;
import com.blogs.blog.posts.application.command.UpdatePostCommand;
import com.blogs.blog.posts.application.port.BlogEventPublisherPort;
import com.blogs.blog.posts.application.query.PostDetailResult;
import com.blogs.blog.posts.application.query.PostRevisionResult;
import com.blogs.blog.posts.application.query.PostSummaryResult;
import com.blogs.blog.posts.domain.event.PostPublishedEvent;
import com.blogs.blog.posts.domain.exception.InvalidPostStateException;
import com.blogs.blog.posts.domain.exception.PostNotFoundException;
import com.blogs.blog.posts.domain.exception.PostSlugAlreadyExistsException;
import com.blogs.blog.posts.domain.model.Post;
import com.blogs.blog.posts.domain.model.PostRevision;
import com.blogs.blog.posts.domain.model.PostStatus;
import com.blogs.blog.posts.domain.repository.PostRepository;
import com.blogs.blog.posts.domain.repository.PostRevisionRepository;
import com.blogs.common.redis.SafeCacheService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PostUseCasesTest {

    @Mock
    private PostRepository postRepository;
    @Mock
    private PostRevisionRepository postRevisionRepository;
    @Mock
    private com.blogs.blog.media.infrastructure.persistence.repository.SpringDataMediaAssetRepository mediaAssetRepository;
    @Mock
    private com.blogs.blog.media.application.port.MediaStoragePort mediaStoragePort;
    @Mock
    private BlogEventPublisherPort eventPublisherPort;
    @Mock
    private SafeCacheService safeCacheService;

    @InjectMocks
    private CreatePostUseCase createPostUseCase;
    @InjectMocks
    private UpdatePostUseCase updatePostUseCase;
    @InjectMocks
    private GetAdminPostUseCase getAdminPostUseCase;
    @InjectMocks
    private ListAdminPostsUseCase listAdminPostsUseCase;
    @InjectMocks
    private PublishPostUseCase publishPostUseCase;
    @InjectMocks
    private SchedulePostUseCase schedulePostUseCase;
    @InjectMocks
    private UnpublishPostUseCase unpublishPostUseCase;
    @InjectMocks
    private TrashPostUseCase trashPostUseCase;
    @InjectMocks
    private RestorePostUseCase restorePostUseCase;
    @InjectMocks
    private HardDeletePostUseCase hardDeletePostUseCase;
    @InjectMocks
    private PostRevisionUseCase postRevisionUseCase;

    private final Instant now = Instant.parse("2026-12-23T00:00:00Z");
    private final UUID authorId = UUID.randomUUID();

    private Post draftPost() {
        return Post.createDraft(authorId, "Hello", "hello", "excerpt", "body", "<p>body</p>", null, false, null, null, null, Set.of(), now);
    }

    @Test
    void createAndUpdatePost_shouldSaveAndCreateRevisionSnapshots() {
        when(postRepository.existsBySlug("hello")).thenReturn(false);
        when(postRepository.save(any(Post.class))).thenAnswer(inv -> inv.getArgument(0));
        when(postRevisionRepository.save(any(PostRevision.class))).thenAnswer(inv -> inv.getArgument(0));

        PostDetailResult created = createPostUseCase.execute(new CreatePostCommand(
                authorId, "Hello", "hello", "excerpt", "body", "<p>body</p>", null, false, null, null, null, Set.of()
        ));
        assertThat(created.slug()).isEqualTo("hello");
        verify(postRevisionRepository).save(any(PostRevision.class));

        when(postRepository.existsBySlug("hello")).thenReturn(true);
        assertThatThrownBy(() -> createPostUseCase.execute(new CreatePostCommand(
                authorId, "Hello", "hello", null, "", "", null, false, null, null, null, Set.of()
        ))).isInstanceOf(PostSlugAlreadyExistsException.class);

        Post existing = draftPost();
        when(postRepository.findById(existing.getId())).thenReturn(Optional.of(existing));
        when(postRepository.existsBySlugAndIdNot("hello-2", existing.getId())).thenReturn(false);
        when(postRevisionRepository.findMaxRevisionNumber(existing.getId())).thenReturn(1);

        PostDetailResult updated = updatePostUseCase.execute(new UpdatePostCommand(
                existing.getId(), authorId, "Hello 2", "hello-2", null, "body2", "<p>body2</p>", null, true, null, null, null, Set.of()
        ));
        assertThat(updated.slug()).isEqualTo("hello-2");
        verify(safeCacheService).evict(UpdatePostUseCase.PUBLIC_POST_SLUG_CACHE_PREFIX + "hello");
        verify(safeCacheService).evict(UpdatePostUseCase.PUBLIC_POST_SLUG_CACHE_PREFIX + "hello-2");

        when(postRepository.existsBySlugAndIdNot("dup", existing.getId())).thenReturn(true);
        assertThatThrownBy(() -> updatePostUseCase.execute(new UpdatePostCommand(
                existing.getId(), authorId, "Dup", "dup", null, "", "", null, false, null, null, null, Set.of()
        ))).isInstanceOf(PostSlugAlreadyExistsException.class);
    }

    @Test
    void listAndGetAdminPosts_shouldWork() {
        Post post = draftPost();
        when(postRepository.findAllForAdmin(PostStatus.DRAFT, null, "he", 1, 100)).thenReturn(List.of(post));
        when(postRepository.findById(any(UUID.class))).thenAnswer(inv ->
                inv.getArgument(0).equals(post.getId()) ? Optional.of(post) : Optional.empty()
        );

        List<PostSummaryResult> list = listAdminPostsUseCase.execute(PostStatus.DRAFT, null, "  he  ", 0, 500);
        assertThat(list).hasSize(1);

        assertThat(getAdminPostUseCase.execute(post.getId()).slug()).isEqualTo("hello");
        assertThatThrownBy(() -> getAdminPostUseCase.execute(UUID.randomUUID()))
                .isInstanceOf(PostNotFoundException.class);
    }

    @Test
    void lifecycleUseCases_shouldTransitionAndPublishEvent() {
        Post post = draftPost();
        when(postRepository.findById(post.getId())).thenReturn(Optional.of(post));
        when(postRepository.save(any(Post.class))).thenAnswer(inv -> inv.getArgument(0));

        assertThat(schedulePostUseCase.execute(new SchedulePostCommand(post.getId(), Instant.now().plusSeconds(3600))).status())
                .isEqualTo(PostStatus.SCHEDULED);

        assertThat(publishPostUseCase.execute(post.getId()).status()).isEqualTo(PostStatus.PUBLISHED);
        verify(eventPublisherPort).publishPostPublished(any(PostPublishedEvent.class));

        assertThat(unpublishPostUseCase.execute(post.getId()).status()).isEqualTo(PostStatus.DRAFT);

        assertThatThrownBy(() -> hardDeletePostUseCase.execute(post.getId()))
                .isInstanceOf(InvalidPostStateException.class);

        assertThat(trashPostUseCase.execute(post.getId()).status()).isEqualTo(PostStatus.TRASHED);
        hardDeletePostUseCase.execute(post.getId());
        verify(postRepository).deleteById(post.getId());

        post.moveToTrash(now);
        assertThat(restorePostUseCase.execute(post.getId()).status()).isEqualTo(PostStatus.DRAFT);
    }

    @Test
    void revisionUseCase_shouldListGetAndRestore() {
        Post post = draftPost();
        PostRevision rev = PostRevision.snapshot(post, authorId, 1, now);
        when(postRevisionRepository.findByPostIdOrderByRevisionNumberDesc(post.getId())).thenReturn(List.of(rev));
        when(postRevisionRepository.findByIdAndPostId(rev.id(), post.getId())).thenReturn(Optional.of(rev));
        when(postRepository.findById(post.getId())).thenReturn(Optional.of(post));
        when(postRepository.save(any(Post.class))).thenAnswer(inv -> inv.getArgument(0));
        when(postRevisionRepository.findMaxRevisionNumber(post.getId())).thenReturn(1);

        List<PostRevisionResult> revs = postRevisionUseCase.listRevisions(post.getId());
        assertThat(revs).hasSize(1);
        assertThat(postRevisionUseCase.getRevision(post.getId(), rev.id()).revisionNumber()).isEqualTo(1);

        PostDetailResult restored = postRevisionUseCase.restoreRevision(post.getId(), rev.id(), authorId, "<p>body</p>");
        assertThat(restored.title()).isEqualTo("Hello");
    }
}
