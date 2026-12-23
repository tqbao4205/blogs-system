package com.blogs.blog.posts.domain.model;

import com.blogs.blog.posts.domain.exception.InvalidPostStateException;
import com.blogs.blog.shared.domain.model.SlugUtils;

import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Aggregate root đại diện cho một bài viết blog (Post).
 * Toàn bộ quy tắc chuyển trạng thái (UC-31 -> UC-37a) được đóng gói tại đây.
 */
public class Post {

    public static final int MAX_TITLE_LENGTH = 255;
    public static final int MAX_SLUG_LENGTH = 280;
    public static final int MAX_EXCERPT_LENGTH = 500;
    private static final int WORDS_PER_MINUTE = 200;

    private final UUID id;                 // Khóa chính định danh duy nhất của bài viết
    private final UUID authorId;           // ID tác giả (tham chiếu logic tới user ở identity-service)
    private String title;                  // Tiêu đề bài viết
    private String slug;                   // Đường dẫn URL thân thiện SEO, duy nhất (VD: "gioi-thieu-spring")
    private String excerpt;                // Tóm tắt ngắn hiển thị ở danh sách bài viết / preview
    private String contentMarkdown;        // Nội dung gốc dạng Markdown để chỉnh sửa
    private String contentHtml;            // Nội dung đã render ra HTML để hiển thị nhanh cho người đọc
    private String coverImageUrl;          // URL ảnh bìa bài viết (lưu trên MinIO)
    private PostStatus status;             // Trạng thái hiện tại: DRAFT, SCHEDULED, PUBLISHED, TRASHED
    private boolean featured;              // Đánh dấu bài viết nổi bật trên trang chủ
    private int readingTimeMin;            // Thời gian đọc ước tính (phút), dựa trên số từ / 200
    private Instant publishedAt;           // Thời điểm bài viết được xuất bản công khai lần đầu
    private Instant scheduledAt;           // Thời điểm hẹn giờ tự động xuất bản (khi status = SCHEDULED)
    private Instant trashedAt;             // Thời điểm chuyển vào thùng rác (xóa mềm)
    private String metaTitle;              // Tiêu đề tùy chỉnh cho SEO (thẻ <title>)
    private String metaDescription;        // Mô tả tùy chỉnh cho SEO (thẻ <meta name="description">)
    private String ogImageUrl;             // Ảnh preview khi chia sẻ mạng xã hội (Open Graph)
    private Set<UUID> tagIds;              // Tập ID các Tag đang gắn với bài viết (bảng post_tags)
    private final Instant createdAt;       // Thời điểm tạo bản nháp đầu tiên
    private Instant updatedAt;             // Thời điểm chỉnh sửa bài viết gần nhất

    public Post(
            UUID id,
            UUID authorId,
            String title,
            String slug,
            String excerpt,
            String contentMarkdown,
            String contentHtml,
            String coverImageUrl,
            PostStatus status,
            boolean featured,
            int readingTimeMin,
            Instant publishedAt,
            Instant scheduledAt,
            Instant trashedAt,
            String metaTitle,
            String metaDescription,
            String ogImageUrl,
            Set<UUID> tagIds,
            Instant createdAt,
            Instant updatedAt
    ) {
        this.id = id;
        this.authorId = authorId;
        this.title = title;
        this.slug = slug;
        this.excerpt = excerpt;
        this.contentMarkdown = contentMarkdown;
        this.contentHtml = contentHtml;
        this.coverImageUrl = coverImageUrl;
        this.status = status;
        this.featured = featured;
        this.readingTimeMin = readingTimeMin;
        this.publishedAt = publishedAt;
        this.scheduledAt = scheduledAt;
        this.trashedAt = trashedAt;
        this.metaTitle = metaTitle;
        this.metaDescription = metaDescription;
        this.ogImageUrl = ogImageUrl;
        this.tagIds = tagIds == null ? new LinkedHashSet<>() : new LinkedHashSet<>(tagIds);
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    /**
     * UC-31: Tạo bản nháp bài viết mới.
     */
    public static Post createDraft(
            UUID authorId,
            String rawTitle,
            String rawSlug,
            String rawExcerpt,
            String contentMarkdown,
            String contentHtml,
            String coverImageUrl,
            boolean featured,
            String metaTitle,
            String metaDescription,
            String ogImageUrl,
            Set<UUID> tagIds,
            Instant now
    ) {
        String title = validateTitle(rawTitle);
        String slug = resolveAndValidateSlug(rawSlug, title);
        String excerpt = normalizeOptional(rawExcerpt, MAX_EXCERPT_LENGTH, "Excerpt");
        String markdown = contentMarkdown == null ? "" : contentMarkdown;
        String html = contentHtml == null ? "" : contentHtml;

        return new Post(
                UUID.randomUUID(),
                authorId,
                title,
                slug,
                excerpt,
                markdown,
                html,
                blankToNull(coverImageUrl),
                PostStatus.DRAFT,
                featured,
                estimateReadingTime(markdown),
                null,
                null,
                null,
                normalizeOptional(metaTitle, MAX_TITLE_LENGTH, "Meta title"),
                normalizeOptional(metaDescription, MAX_EXCERPT_LENGTH, "Meta description"),
                blankToNull(ogImageUrl),
                tagIds,
                now,
                now
        );
    }

    /**
     * UC-32: Cập nhật nội dung bài viết.
     */
    public void updateContent(
            String rawTitle,
            String rawSlug,
            String rawExcerpt,
            String contentMarkdown,
            String contentHtml,
            String coverImageUrl,
            boolean featured,
            String metaTitle,
            String metaDescription,
            String ogImageUrl,
            Set<UUID> tagIds,
            Instant now
    ) {
        if (this.status == PostStatus.TRASHED) {
            throw new InvalidPostStateException("Cannot edit a trashed post. Restore it first.");
        }
        this.title = validateTitle(rawTitle);
        this.slug = resolveAndValidateSlug(rawSlug, this.title);
        this.excerpt = normalizeOptional(rawExcerpt, MAX_EXCERPT_LENGTH, "Excerpt");
        this.contentMarkdown = contentMarkdown == null ? "" : contentMarkdown;
        this.contentHtml = contentHtml == null ? "" : contentHtml;
        this.coverImageUrl = blankToNull(coverImageUrl);
        this.featured = featured;
        this.readingTimeMin = estimateReadingTime(this.contentMarkdown);
        this.metaTitle = normalizeOptional(metaTitle, MAX_TITLE_LENGTH, "Meta title");
        this.metaDescription = normalizeOptional(metaDescription, MAX_EXCERPT_LENGTH, "Meta description");
        this.ogImageUrl = blankToNull(ogImageUrl);
        this.tagIds = tagIds == null ? new LinkedHashSet<>() : new LinkedHashSet<>(tagIds);
        this.updatedAt = now;
    }

    /**
     * UC-34: Xuất bản bài viết ngay.
     */
    public void publish(Instant now) {
        if (this.status == PostStatus.TRASHED) {
            throw new InvalidPostStateException("Cannot publish a trashed post. Restore it first.");
        }
        this.status = PostStatus.PUBLISHED;
        if (this.publishedAt == null) {
            this.publishedAt = now;
        }
        this.scheduledAt = null;
        this.updatedAt = now;
    }

    /**
     * UC-35: Hẹn giờ tự động xuất bản (scheduledAt phải ở tương lai).
     */
    public void schedule(Instant scheduledAt, Instant now) {
        if (this.status == PostStatus.TRASHED) {
            throw new InvalidPostStateException("Cannot schedule a trashed post.");
        }
        if (scheduledAt == null || !scheduledAt.isAfter(now)) {
            throw new IllegalArgumentException("Scheduled time must be in the future");
        }
        this.status = PostStatus.SCHEDULED;
        this.scheduledAt = scheduledAt;
        this.updatedAt = now;
    }

    /**
     * UC-36: Gỡ bài viết về trạng thái nháp.
     */
    public void unpublish(Instant now) {
        if (this.status == PostStatus.TRASHED) {
            throw new InvalidPostStateException("Cannot unpublish a trashed post.");
        }
        this.status = PostStatus.DRAFT;
        this.scheduledAt = null;
        this.updatedAt = now;
    }

    /**
     * UC-37: Xóa mềm bài viết (chuyển vào Thùng rác).
     */
    public void moveToTrash(Instant now) {
        this.status = PostStatus.TRASHED;
        this.scheduledAt = null;
        this.trashedAt = now;
        this.updatedAt = now;
    }

    /**
     * UC-37a: Khôi phục bài viết từ Thùng rác về trạng thái DRAFT để kiểm tra trước khi đăng lại.
     */
    public void restoreFromTrash(Instant now) {
        if (this.status != PostStatus.TRASHED) {
            throw new InvalidPostStateException("Only trashed posts can be restored.");
        }
        this.status = PostStatus.DRAFT;
        this.trashedAt = null;
        this.updatedAt = now;
    }

    /**
     * UC-41: Khôi phục nội dung bài viết từ một bản Revision cũ.
     */
    public void restoreRevisionContent(String title, String excerpt, String contentMarkdown, String contentHtml, Instant now) {
        if (this.status == PostStatus.TRASHED) {
            throw new InvalidPostStateException("Cannot restore revision for a trashed post.");
        }
        this.title = validateTitle(title);
        this.excerpt = normalizeOptional(excerpt, MAX_EXCERPT_LENGTH, "Excerpt");
        this.contentMarkdown = contentMarkdown == null ? "" : contentMarkdown;
        this.contentHtml = contentHtml == null ? "" : contentHtml;
        this.readingTimeMin = estimateReadingTime(this.contentMarkdown);
        this.updatedAt = now;
    }

    private static int estimateReadingTime(String markdown) {
        if (markdown == null || markdown.isBlank()) {
            return 1;
        }
        int wordCount = markdown.trim().split("\\s+").length;
        return Math.max(1, (int) Math.ceil((double) wordCount / WORDS_PER_MINUTE));
    }

    private static String validateTitle(String rawTitle) {
        if (rawTitle == null || rawTitle.isBlank()) {
            throw new IllegalArgumentException("Post title is required");
        }
        String trimmed = rawTitle.trim();
        if (trimmed.length() > MAX_TITLE_LENGTH) {
            throw new IllegalArgumentException("Post title must be at most " + MAX_TITLE_LENGTH + " characters");
        }
        return trimmed;
    }

    private static String resolveAndValidateSlug(String rawSlug, String fallbackTitle) {
        String source = (rawSlug == null || rawSlug.isBlank()) ? fallbackTitle : rawSlug;
        String slug = SlugUtils.toSlug(source);
        if (slug.isBlank()) {
            throw new IllegalArgumentException("Post slug cannot be empty");
        }
        if (slug.length() > MAX_SLUG_LENGTH) {
            throw new IllegalArgumentException("Post slug must be at most " + MAX_SLUG_LENGTH + " characters");
        }
        return slug;
    }

    private static String normalizeOptional(String value, int maxLength, String fieldName) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String trimmed = value.trim();
        if (trimmed.length() > maxLength) {
            throw new IllegalArgumentException(fieldName + " must be at most " + maxLength + " characters");
        }
        return trimmed;
    }

    private static String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }

    public UUID getId() { return id; }
    public UUID getAuthorId() { return authorId; }
    public String getTitle() { return title; }
    public String getSlug() { return slug; }
    public String getExcerpt() { return excerpt; }
    public String getContentMarkdown() { return contentMarkdown; }
    public String getContentHtml() { return contentHtml; }
    public String getCoverImageUrl() { return coverImageUrl; }
    public PostStatus getStatus() { return status; }
    public boolean isFeatured() { return featured; }
    public int getReadingTimeMin() { return readingTimeMin; }
    public Instant getPublishedAt() { return publishedAt; }
    public Instant getScheduledAt() { return scheduledAt; }
    public Instant getTrashedAt() { return trashedAt; }
    public String getMetaTitle() { return metaTitle; }
    public String getMetaDescription() { return metaDescription; }
    public String getOgImageUrl() { return ogImageUrl; }
    public Set<UUID> getTagIds() { return tagIds; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
