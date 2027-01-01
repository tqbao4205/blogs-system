package com.blogs.blog.integration;

import com.blogs.blog.posts.application.command.CreatePostCommand;
import com.blogs.blog.posts.application.command.UpdatePostCommand;
import com.blogs.blog.posts.application.query.PostDetailResult;
import com.blogs.blog.posts.application.query.PostRevisionResult;
import com.blogs.blog.posts.application.usecase.CreatePostUseCase;
import com.blogs.blog.posts.application.usecase.PostRevisionUseCase;
import com.blogs.blog.posts.application.usecase.PublishPostUseCase;
import com.blogs.blog.posts.application.usecase.UpdatePostUseCase;
import com.blogs.blog.posts.infrastructure.scheduler.ScheduledPostPublisherJob;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration Test cho Posts trên PostgreSQL thật:
 * - Auto-pruning post_revisions theo max-revisions=3 và restore không tạo bản rác.
 * - Publish bài viết ghi đồng thời POST_PUBLISHED vào outbox_events.
 * - Full-Text Search (tsvector) chỉ trả bài PUBLISHED.
 * - ScheduledPostPublisherJob tự xuất bản bài đã đến giờ hẹn.
 */
class BlogPostsAndSearchIT extends AbstractBlogIntegrationTest {

    @Autowired private CreatePostUseCase createPostUseCase;
    @Autowired private UpdatePostUseCase updatePostUseCase;
    @Autowired private PublishPostUseCase publishPostUseCase;
    @Autowired private PostRevisionUseCase postRevisionUseCase;
    @Autowired private ScheduledPostPublisherJob scheduledPostPublisherJob;

    @Test
    void updatePrunesOldRevisionsAndRestoreDoesNotCreateDuplicateRevision() {
        UUID authorId = UUID.randomUUID();
        PostDetailResult created = createPostUseCase.execute(new CreatePostCommand(
                authorId, "Title v1", "title-v1", "Excerpt 1", "Body v1", "<p>Body v1</p>",
                null, false, null, null, null, Set.of()));

        for (int i = 2; i <= 5; i++) {
            updatePostUseCase.execute(new UpdatePostCommand(
                    created.id(), authorId, "Title v" + i, "title-v1", "Excerpt " + i,
                    "Body v" + i, "<p>Body v" + i + "</p>", null, false, null, null, null, Set.of()));
        }

        // Cấu hình app.posts.max-revisions=3 -> chỉ còn 3 bản mới nhất: #5, #4, #3
        List<PostRevisionResult> revisions = postRevisionUseCase.listRevisions(created.id());
        assertThat(revisions).hasSize(3);
        assertThat(revisions.stream().map(PostRevisionResult::revisionNumber).toList())
                .containsExactly(5, 4, 3);

        // Khôi phục về bản #3 -> nội dung trở về Title v3 và tổng số revisions vẫn là 3
        PostRevisionResult rev3 = revisions.get(2);
        PostDetailResult restored = postRevisionUseCase.restoreRevision(created.id(), rev3.id(), authorId, "<p>Body v3</p>");
        assertThat(restored.title()).isEqualTo("Title v3");
        assertThat(postRevisionUseCase.listRevisions(created.id())).hasSize(3);
    }

    @Test
    void publishWritesOutboxEventAndFullTextSearchFindsOnlyPublishedPosts() throws Exception {
        UUID authorId = UUID.randomUUID();
        PostDetailResult pub = createPostUseCase.execute(new CreatePostCommand(
                authorId, "Kubernetes Production Guide", "k8s-guide", "K8s clusters",
                "Running Kubernetes cleanly", "<p>Running Kubernetes cleanly</p>",
                null, true, null, null, null, Set.of()));
        createPostUseCase.execute(new CreatePostCommand(
                authorId, "Kubernetes Secret Draft", "k8s-draft", "Draft only",
                "Hidden Kubernetes notes", "<p>Hidden Kubernetes notes</p>",
                null, false, null, null, null, Set.of()));

        publishPostUseCase.execute(pub.id());

        List<Map<String, Object>> events = jdbcTemplate.queryForList(
                "SELECT aggregate_type, event_type, status, payload::text AS payload FROM outbox_events WHERE aggregate_id = ?",
                pub.id());
        assertThat(events).hasSize(1);
        assertThat(events.get(0).get("event_type")).isEqualTo("POST_PUBLISHED");
        assertThat(events.get(0).get("status")).isEqualTo("PENDING");

        // PostgreSQL Full-Text Search chỉ trả bài PUBLISHED
        mockMvc.perform(get("/api/v1/posts/search").param("q", "Kubernetes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].slug").value("k8s-guide"));
    }

    @Test
    void scheduledPostPublisherJobAutoPublishesDuePost() {
        UUID authorId = UUID.randomUUID();
        PostDetailResult draft = createPostUseCase.execute(new CreatePostCommand(
                authorId, "Scheduled Story", "scheduled-story", "Excerpt",
                "Body", "<p>Body</p>", null, false, null, null, null, Set.of()));

        // Đặt trực tiếp trạng thái SCHEDULED với scheduled_at trong quá khứ 5 phút
        jdbcTemplate.update(
                "UPDATE posts SET status = 'SCHEDULED', scheduled_at = ? WHERE id = ?",
                Timestamp.from(Instant.now().minusSeconds(300)), draft.id());

        scheduledPostPublisherJob.publishDuePosts();

        String status = jdbcTemplate.queryForObject("SELECT status FROM posts WHERE id = ?", String.class, draft.id());
        assertThat(status).isEqualTo("PUBLISHED");
        Integer outboxCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM outbox_events WHERE aggregate_id = ? AND event_type = 'POST_PUBLISHED'",
                Integer.class, draft.id());
        assertThat(outboxCount).isEqualTo(1);
    }
}
