package com.blogs.blog.pages.infrastructure;

import com.blogs.blog.pages.domain.StaticPage;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "pages")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class StaticPageJpaEntity {

    @Id
    private UUID id;

    @Column(name = "author_id", nullable = false)
    private UUID authorId;

    @Column(nullable = false, length = 255)
    private String title;

    @Column(nullable = false, unique = true, length = 280)
    private String slug;

    @Column(name = "content_markdown", nullable = false, columnDefinition = "TEXT")
    private String contentMarkdown;

    @Column(name = "content_html", nullable = false, columnDefinition = "TEXT")
    private String contentHtml;

    @Column(name = "cover_image_url", length = 500)
    private String coverImageUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private StaticPage.Status status;

    @Column(name = "published_at")
    private Instant publishedAt;

    @Column(name = "trashed_at")
    private Instant trashedAt;

    @Column(name = "meta_title", length = 255)
    private String metaTitle;

    @Column(name = "meta_description", length = 500)
    private String metaDescription;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public StaticPage toDomain() {
        return new StaticPage(id, authorId, title, slug, contentMarkdown, contentHtml, coverImageUrl,
                status, publishedAt, trashedAt, metaTitle, metaDescription, createdAt, updatedAt);
    }

    public static StaticPageJpaEntity fromDomain(StaticPage p) {
        return new StaticPageJpaEntity(p.getId(), p.getAuthorId(), p.getTitle(), p.getSlug(),
                p.getContentMarkdown(), p.getContentHtml(), p.getCoverImageUrl(), p.getStatus(),
                p.getPublishedAt(), p.getTrashedAt(), p.getMetaTitle(), p.getMetaDescription(),
                p.getCreatedAt(), p.getUpdatedAt());
    }
}
