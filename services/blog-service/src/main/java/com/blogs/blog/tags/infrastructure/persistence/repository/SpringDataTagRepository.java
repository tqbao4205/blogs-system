package com.blogs.blog.tags.infrastructure.persistence.repository;

import com.blogs.blog.tags.infrastructure.persistence.entity.TagJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SpringDataTagRepository extends JpaRepository<TagJpaEntity, UUID> {

    Optional<TagJpaEntity> findBySlug(String slug);

    boolean existsBySlug(String slug);

    boolean existsBySlugAndIdNot(String slug, UUID id);

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, UUID id);

    /**
     * Projection cho query native lấy Tag kèm số lượng bài viết.
     */
    interface TagWithCountProjection {
        TagJpaEntity getTag();
        long getPostCount();
    }

    /**
     * Danh sách Tag cho Admin (UC-48) kèm đếm số bài chưa xóa mềm (status <> 'TRASHED').
     * Luôn truyền "" thay vì null cho tham số :q để tránh lỗi kiểu bytea trên PostgreSQL.
     */
    @Query(value = """
            SELECT t.id, t.name, t.slug, t.description, t.created_at, t.updated_at,
                   COUNT(p.id) AS post_count
            FROM tags t
            LEFT JOIN post_tags pt ON pt.tag_id = t.id
            LEFT JOIN posts p ON p.id = pt.post_id AND p.status <> 'TRASHED'
            WHERE (:q = '' OR LOWER(t.name) LIKE LOWER(CONCAT('%', :q, '%'))
                   OR LOWER(t.slug) LIKE LOWER(CONCAT('%', :q, '%')))
            GROUP BY t.id
            ORDER BY
                CASE WHEN :sort = 'posts_count_desc' THEN COUNT(p.id) END DESC NULLS LAST,
                LOWER(t.name) ASC
            LIMIT :limit OFFSET :offset
            """, nativeQuery = true)
    List<Object[]> findAllForAdminRaw(
            @Param("q") String query,
            @Param("sort") String sort,
            @Param("limit") int limit,
            @Param("offset") int offset
    );

    @Query(value = """
            SELECT COUNT(*)
            FROM tags t
            WHERE (:q = '' OR LOWER(t.name) LIKE LOWER(CONCAT('%', :q, '%'))
                   OR LOWER(t.slug) LIKE LOWER(CONCAT('%', :q, '%')))
            """, nativeQuery = true)
    long countForAdmin(@Param("q") String query);

    /**
     * Chỉ lấy những Tag đang có ít nhất 1 bài viết PUBLISHED cho trang công khai.
     */
    @Query(value = """
            SELECT t.id, t.name, t.slug, t.description, t.created_at, t.updated_at,
                   COUNT(p.id) AS post_count
            FROM tags t
            INNER JOIN post_tags pt ON pt.tag_id = t.id
            INNER JOIN posts p ON p.id = pt.post_id AND p.status = 'PUBLISHED'
            GROUP BY t.id
            ORDER BY LOWER(t.name) ASC
            """, nativeQuery = true)
    List<Object[]> findPublicTagsRaw();
}
