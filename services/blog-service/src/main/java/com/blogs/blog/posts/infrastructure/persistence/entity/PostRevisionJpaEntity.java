package com.blogs.blog.posts.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

/**
 * JPA Entity ánh xạ bảng post_revisions trong blog_db.
 */
@Entity
@Table(name = "post_revisions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PostRevisionJpaEntity {

    @Id
    private UUID id;

    @Column(name = "post_id", nullable = false)
    private UUID postId;

    @Column(name = "editor_id", nullable = false)
    private UUID editorId;

    @Column(name = "revision_number", nullable = false)
    private int revisionNumber;

    @Column(nullable = false, length = 255)
    private String title;

    @Column(length = 500)
    private String excerpt;

    @Column(name = "content_markdown", nullable = false, columnDefinition = "TEXT")
    private String contentMarkdown;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
}
