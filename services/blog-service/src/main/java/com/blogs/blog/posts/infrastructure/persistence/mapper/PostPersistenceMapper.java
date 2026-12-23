package com.blogs.blog.posts.infrastructure.persistence.mapper;

import com.blogs.blog.posts.domain.model.Post;
import com.blogs.blog.posts.domain.model.PostRevision;
import com.blogs.blog.posts.infrastructure.persistence.entity.PostJpaEntity;
import com.blogs.blog.posts.infrastructure.persistence.entity.PostRevisionJpaEntity;
import org.springframework.stereotype.Component;

import java.util.LinkedHashSet;

/**
 * Mapper chuyển đổi giữa Domain model (Post, PostRevision) và JPA Entity.
 */
@Component
public class PostPersistenceMapper {

    public PostJpaEntity toEntity(Post post) {
        if (post == null) {
            return null;
        }
        return new PostJpaEntity(
                post.getId(),
                post.getAuthorId(),
                post.getTitle(),
                post.getSlug(),
                post.getExcerpt(),
                post.getContentMarkdown(),
                post.getContentHtml(),
                post.getCoverImageUrl(),
                post.getStatus(),
                post.isFeatured(),
                post.getReadingTimeMin(),
                post.getPublishedAt(),
                post.getScheduledAt(),
                post.getTrashedAt(),
                post.getMetaTitle(),
                post.getMetaDescription(),
                post.getOgImageUrl(),
                post.getTagIds() == null ? new LinkedHashSet<>() : new LinkedHashSet<>(post.getTagIds()),
                post.getCreatedAt(),
                post.getUpdatedAt()
        );
    }

    public Post toDomain(PostJpaEntity entity) {
        if (entity == null) {
            return null;
        }
        return new Post(
                entity.getId(),
                entity.getAuthorId(),
                entity.getTitle(),
                entity.getSlug(),
                entity.getExcerpt(),
                entity.getContentMarkdown(),
                entity.getContentHtml(),
                entity.getCoverImageUrl(),
                entity.getStatus(),
                entity.isFeatured(),
                entity.getReadingTimeMin(),
                entity.getPublishedAt(),
                entity.getScheduledAt(),
                entity.getTrashedAt(),
                entity.getMetaTitle(),
                entity.getMetaDescription(),
                entity.getOgImageUrl(),
                entity.getTagIds(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    public PostRevisionJpaEntity toRevisionEntity(PostRevision revision) {
        if (revision == null) {
            return null;
        }
        return new PostRevisionJpaEntity(
                revision.id(),
                revision.postId(),
                revision.editorId(),
                revision.revisionNumber(),
                revision.title(),
                revision.excerpt(),
                revision.contentMarkdown(),
                revision.createdAt()
        );
    }

    public PostRevision toRevisionDomain(PostRevisionJpaEntity entity) {
        if (entity == null) {
            return null;
        }
        return new PostRevision(
                entity.getId(),
                entity.getPostId(),
                entity.getEditorId(),
                entity.getRevisionNumber(),
                entity.getTitle(),
                entity.getExcerpt(),
                entity.getContentMarkdown(),
                entity.getCreatedAt()
        );
    }
}
