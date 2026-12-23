package com.blogs.blog.posts.infrastructure.persistence.repository;

import com.blogs.blog.posts.domain.model.PostStatus;
import com.blogs.blog.posts.infrastructure.persistence.entity.PostJpaEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SpringDataPostRepository extends JpaRepository<PostJpaEntity, UUID> {

    Optional<PostJpaEntity> findBySlug(String slug);

    boolean existsBySlug(String slug);

    boolean existsBySlugAndIdNot(String slug, UUID id);

    /**
     * Lọc danh sách bài viết cho Admin (UC-30).
     * Lưu ý: luôn truyền "" thay vì null cho :q để tránh lỗi kiểu bytea trên PostgreSQL.
     */
    @Query("""
            SELECT DISTINCT p FROM PostJpaEntity p
            LEFT JOIN p.tagIds t
            WHERE (:status IS NULL OR p.status = :status)
              AND (:tagId IS NULL OR t = :tagId)
              AND (:q = '' OR LOWER(p.title) LIKE LOWER(CONCAT('%', :q, '%'))
                   OR LOWER(p.slug) LIKE LOWER(CONCAT('%', :q, '%')))
            ORDER BY p.updatedAt DESC
            """)
    List<PostJpaEntity> findAllForAdmin(
            @Param("status") PostStatus status,
            @Param("tagId") UUID tagId,
            @Param("q") String query,
            Pageable pageable
    );

    @Query("""
            SELECT COUNT(DISTINCT p) FROM PostJpaEntity p
            LEFT JOIN p.tagIds t
            WHERE (:status IS NULL OR p.status = :status)
              AND (:tagId IS NULL OR t = :tagId)
              AND (:q = '' OR LOWER(p.title) LIKE LOWER(CONCAT('%', :q, '%'))
                   OR LOWER(p.slug) LIKE LOWER(CONCAT('%', :q, '%')))
            """)
    long countForAdmin(
            @Param("status") PostStatus status,
            @Param("tagId") UUID tagId,
            @Param("q") String query
    );

    /**
     * Tìm các bài viết hẹn giờ đã đến hạn xuất bản (UC-71).
     */
    @Query("""
            SELECT p FROM PostJpaEntity p
            WHERE p.status = 'SCHEDULED' AND p.scheduledAt <= :now
            ORDER BY p.scheduledAt ASC
            """)
    List<PostJpaEntity> findDueScheduledPosts(@Param("now") Instant now);

    @Query("""
            SELECT DISTINCT p FROM PostJpaEntity p
            LEFT JOIN p.tagIds t
            WHERE p.status = 'PUBLISHED'
              AND (:tagId IS NULL OR t = :tagId)
              AND (:featured IS NULL OR p.featured = :featured)
            ORDER BY p.publishedAt DESC
            """)
    List<PostJpaEntity> findPublicPosts(
            @Param("tagId") UUID tagId,
            @Param("featured") Boolean featured,
            Pageable pageable
    );

    @Query("""
            SELECT COUNT(DISTINCT p) FROM PostJpaEntity p
            LEFT JOIN p.tagIds t
            WHERE p.status = 'PUBLISHED'
              AND (:tagId IS NULL OR t = :tagId)
              AND (:featured IS NULL OR p.featured = :featured)
            """)
    long countPublicPosts(
            @Param("tagId") UUID tagId,
            @Param("featured") Boolean featured
    );

    @Query(value = """
            SELECT p.* FROM posts p
            WHERE p.status = 'PUBLISHED'
              AND (p.search_vector @@ plainto_tsquery('english', :q)
                   OR LOWER(p.title) LIKE LOWER(CONCAT('%', :q, '%')))
            ORDER BY ts_rank(p.search_vector, plainto_tsquery('english', :q)) DESC,
                     p.published_at DESC
            LIMIT :limit OFFSET :offset
            """, nativeQuery = true)
    List<PostJpaEntity> searchPublicPosts(
            @Param("q") String query,
            @Param("limit") int limit,
            @Param("offset") int offset
    );
}
