package com.blogs.blog.pages.domain;

import com.blogs.blog.shared.domain.model.SlugUtils;

import java.time.Instant;
import java.util.UUID;

/**
 * Aggregate root đại diện cho một Trang tĩnh (Static Page: About, Contact, Privacy...) (UC-42 -> UC-47b).
 */
public class StaticPage {

    public enum Status { DRAFT, PUBLISHED, TRASHED }

    private final UUID id;
    private final UUID authorId;
    private String title;
    private String slug;
    private String contentMarkdown;
    private String contentHtml;
    private String coverImageUrl;
    private Status status;
    private Instant publishedAt;
    private Instant trashedAt;
    private String metaTitle;
    private String metaDescription;
    private final Instant createdAt;
    private Instant updatedAt;

    public StaticPage(
            UUID id, UUID authorId, String title, String slug, String contentMarkdown,
            String contentHtml, String coverImageUrl, Status status, Instant publishedAt,
            Instant trashedAt, String metaTitle, String metaDescription, Instant createdAt, Instant updatedAt
    ) {
        this.id = id;
        this.authorId = authorId;
        this.title = title;
        this.slug = slug;
        this.contentMarkdown = contentMarkdown;
        this.contentHtml = contentHtml;
        this.coverImageUrl = coverImageUrl;
        this.status = status;
        this.publishedAt = publishedAt;
        this.trashedAt = trashedAt;
        this.metaTitle = metaTitle;
        this.metaDescription = metaDescription;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static StaticPage createDraft(
            UUID authorId, String rawTitle, String rawSlug, String contentMarkdown,
            String contentHtml, String coverImageUrl, String metaTitle, String metaDescription, Instant now
    ) {
        if (rawTitle == null || rawTitle.isBlank()) {
            throw new IllegalArgumentException("Page title is required");
        }
        String title = rawTitle.trim();
        String slug = SlugUtils.toSlug((rawSlug == null || rawSlug.isBlank()) ? title : rawSlug);
        return new StaticPage(
                UUID.randomUUID(), authorId, title, slug,
                contentMarkdown == null ? "" : contentMarkdown,
                contentHtml == null ? "" : contentHtml,
                coverImageUrl, Status.DRAFT, null, null, metaTitle, metaDescription, now, now
        );
    }

    public void update(String rawTitle, String rawSlug, String contentMarkdown, String contentHtml,
                       String coverImageUrl, String metaTitle, String metaDescription, Instant now) {
        if (this.status == Status.TRASHED) {
            throw new IllegalStateException("Cannot edit a trashed page");
        }
        this.title = rawTitle.trim();
        this.slug = SlugUtils.toSlug((rawSlug == null || rawSlug.isBlank()) ? this.title : rawSlug);
        this.contentMarkdown = contentMarkdown == null ? "" : contentMarkdown;
        this.contentHtml = contentHtml == null ? "" : contentHtml;
        this.coverImageUrl = coverImageUrl;
        this.metaTitle = metaTitle;
        this.metaDescription = metaDescription;
        this.updatedAt = now;
    }

    public void publish(Instant now) {
        this.status = Status.PUBLISHED;
        if (this.publishedAt == null) this.publishedAt = now;
        this.updatedAt = now;
    }

    public void unpublish(Instant now) {
        this.status = Status.DRAFT;
        this.updatedAt = now;
    }

    public void trash(Instant now) {
        this.status = Status.TRASHED;
        this.trashedAt = now;
        this.updatedAt = now;
    }

    public void restore(Instant now) {
        this.status = Status.DRAFT;
        this.trashedAt = null;
        this.updatedAt = now;
    }

    public UUID getId() { return id; }
    public UUID getAuthorId() { return authorId; }
    public String getTitle() { return title; }
    public String getSlug() { return slug; }
    public String getContentMarkdown() { return contentMarkdown; }
    public String getContentHtml() { return contentHtml; }
    public String getCoverImageUrl() { return coverImageUrl; }
    public Status getStatus() { return status; }
    public Instant getPublishedAt() { return publishedAt; }
    public Instant getTrashedAt() { return trashedAt; }
    public String getMetaTitle() { return metaTitle; }
    public String getMetaDescription() { return metaDescription; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
