package com.blogs.blog.integration;

import com.blogs.blog.media.infrastructure.scheduler.OrphanMediaCleanupJob;
import com.blogs.blog.posts.application.command.CreatePostCommand;
import com.blogs.blog.posts.application.query.PostDetailResult;
import com.blogs.blog.posts.application.usecase.CreatePostUseCase;
import com.blogs.blog.posts.application.usecase.HardDeletePostUseCase;
import com.blogs.blog.posts.application.usecase.TrashPostUseCase;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.sql.Timestamp;
import java.time.Duration;
import java.time.Instant;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

/**
 * Integration Test kiểm chứng câu native SQL findOrphanAssets (OrphanMediaCleanupJob)
 * với đủ 5 tình huống tham chiếu trên PostgreSQL thật, và HardDeletePostUseCase dọn sạch media.
 */
class BlogMediaCleanupIT extends AbstractBlogIntegrationTest {

    @Autowired private OrphanMediaCleanupJob orphanMediaCleanupJob;
    @Autowired private CreatePostUseCase createPostUseCase;
    @Autowired private TrashPostUseCase trashPostUseCase;
    @Autowired private HardDeletePostUseCase hardDeletePostUseCase;

    private UUID insertMedia(UUID uploaderId, UUID postId, String key, String url, Instant createdAt) {
        UUID id = UUID.randomUUID();
        jdbcTemplate.update(
                """
                INSERT INTO media_assets (id, uploader_id, post_id, file_name, object_key, url, content_type, size_bytes, created_at)
                VALUES (?, ?, ?, 'img.png', ?, ?, 'image/png', 1024, ?)
                """,
                id, uploaderId, postId, key, url, Timestamp.from(createdAt));
        return id;
    }

    @Test
    void orphanMediaCleanupJobDeletesOnlyTrueUnreferencedOldOrphans() {
        UUID uploaderId = UUID.randomUUID();
        Instant oldTime = Instant.now().minus(Duration.ofHours(48));
        Instant recentTime = Instant.now().minus(Duration.ofHours(2));

        String trueOrphanUrl = "http://minio/media/true-orphan.png";
        String recentOrphanUrl = "http://minio/media/recent-orphan.png";
        String postCoverUrl = "http://minio/media/post-cover.png";
        String revisionUrl = "http://minio/media/in-revision.png";
        String pageUrl = "http://minio/media/in-page.png";

        // Tạo 1 post có coverImageUrl = postCoverUrl và revision chứa revisionUrl
        PostDetailResult post = createPostUseCase.execute(new CreatePostCommand(
                uploaderId, "Media Post", "media-post", "Ex",
                "Markdown with " + revisionUrl, "<p>Body</p>", postCoverUrl,
                false, null, null, null, Set.of()));

        // Tạo 1 page chứa pageUrl
        jdbcTemplate.update(
                """
                INSERT INTO pages (id, author_id, title, slug, content_markdown, content_html, status, created_at, updated_at)
                VALUES (?, ?, 'About', 'about', 'about', ?, 'PUBLISHED', NOW(), NOW())
                """,
                UUID.randomUUID(), uploaderId, "<img src=\"" + pageUrl + "\"/>");

        UUID trueOrphanId = insertMedia(uploaderId, null, "media/true-orphan.png", trueOrphanUrl, oldTime);
        UUID recentOrphanId = insertMedia(uploaderId, null, "media/recent-orphan.png", recentOrphanUrl, recentTime);
        UUID postCoverId = insertMedia(uploaderId, null, "media/post-cover.png", postCoverUrl, oldTime);
        UUID revisionMediaId = insertMedia(uploaderId, null, "media/in-revision.png", revisionUrl, oldTime);
        UUID pageMediaId = insertMedia(uploaderId, null, "media/in-page.png", pageUrl, oldTime);
        UUID linkedMediaId = insertMedia(uploaderId, post.id(), "media/linked.png", "http://minio/media/linked.png", oldTime);

        orphanMediaCleanupJob.cleanupOrphanMedia();

        // Chỉ trueOrphanId bị xóa
        assertThat(jdbcTemplate.queryForObject("SELECT COUNT(*) FROM media_assets WHERE id = ?", Integer.class, trueOrphanId)).isZero();
        verify(mediaStoragePort).delete("media/true-orphan.png");

        // 5 ảnh còn lại phải được giữ nguyên
        for (UUID kept : new UUID[]{recentOrphanId, postCoverId, revisionMediaId, pageMediaId, linkedMediaId}) {
            assertThat(jdbcTemplate.queryForObject("SELECT COUNT(*) FROM media_assets WHERE id = ?", Integer.class, kept)).isEqualTo(1);
        }
        verify(mediaStoragePort, never()).delete("media/in-revision.png");
        verify(mediaStoragePort, never()).delete("media/in-page.png");
    }

    @Test
    void hardDeletePostRemovesAssociatedMediaFromStorageAndDb() {
        UUID authorId = UUID.randomUUID();
        String inlineUrl = "http://minio/media/inline-1.png";
        PostDetailResult post = createPostUseCase.execute(new CreatePostCommand(
                authorId, "To Delete", "to-delete", "Ex",
                "md", "<p><img src=\"" + inlineUrl + "\"/></p>", null,
                false, null, null, null, Set.of()));

        UUID byPostId = insertMedia(authorId, post.id(), "media/by-post-id.png", "http://minio/media/by-post-id.png", Instant.now());
        UUID byInlineUrl = insertMedia(authorId, null, "media/inline-1.png", inlineUrl, Instant.now());

        trashPostUseCase.execute(post.id());
        hardDeletePostUseCase.execute(post.id());

        assertThat(jdbcTemplate.queryForObject("SELECT COUNT(*) FROM posts WHERE id = ?", Integer.class, post.id())).isZero();
        assertThat(jdbcTemplate.queryForObject("SELECT COUNT(*) FROM media_assets WHERE id IN (?, ?)", Integer.class, byPostId, byInlineUrl)).isZero();
        verify(mediaStoragePort).delete("media/by-post-id.png");
        verify(mediaStoragePort).delete("media/inline-1.png");
    }
}
