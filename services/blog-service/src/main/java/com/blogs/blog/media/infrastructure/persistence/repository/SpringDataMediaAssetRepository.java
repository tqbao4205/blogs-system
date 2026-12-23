package com.blogs.blog.media.infrastructure.persistence.repository;

import com.blogs.blog.media.infrastructure.persistence.entity.MediaAssetJpaEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface SpringDataMediaAssetRepository extends JpaRepository<MediaAssetJpaEntity, UUID> {

    @Query("""
            SELECT m FROM MediaAssetJpaEntity m
            WHERE (:q = '' OR LOWER(m.fileName) LIKE LOWER(CONCAT('%', :q, '%')))
            ORDER BY m.createdAt DESC
            """)
    List<MediaAssetJpaEntity> findAllFiltered(@Param("q") String query, Pageable pageable);

    List<MediaAssetJpaEntity> findByPostId(UUID postId);

    java.util.Optional<MediaAssetJpaEntity> findByUrl(String url);

    /**
     * Tìm ảnh mồ côi (post_id IS NULL, cũ hơn cutoff) và không còn được tham chiếu trong posts/pages.
     */
    @Query(value = """
            SELECT m.* FROM media_assets m
            WHERE m.post_id IS NULL
              AND m.created_at < :cutoff
              AND NOT EXISTS (
                  SELECT 1 FROM posts p
                  WHERE p.cover_image_url = m.url
                     OR p.content_html LIKE CONCAT('%', m.url, '%')
              )
              AND NOT EXISTS (
                  SELECT 1 FROM pages pg
                  WHERE pg.cover_image_url = m.url
                     OR pg.content_html LIKE CONCAT('%', m.url, '%')
              )
              AND NOT EXISTS (
                  SELECT 1 FROM post_revisions r
                  WHERE r.content_markdown LIKE CONCAT('%', m.url, '%')
              )
            """, nativeQuery = true)
    List<MediaAssetJpaEntity> findOrphanAssets(@Param("cutoff") java.time.Instant cutoff);
}
