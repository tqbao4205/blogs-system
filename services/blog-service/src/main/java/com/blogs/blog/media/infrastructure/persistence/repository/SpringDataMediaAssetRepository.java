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
}
