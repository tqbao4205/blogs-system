package com.blogs.blog.posts.infrastructure.persistence.repository;

import com.blogs.blog.posts.infrastructure.persistence.entity.PostRevisionJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SpringDataPostRevisionRepository extends JpaRepository<PostRevisionJpaEntity, UUID> {

    List<PostRevisionJpaEntity> findByPostIdOrderByRevisionNumberDesc(UUID postId);

    Optional<PostRevisionJpaEntity> findByIdAndPostId(UUID id, UUID postId);

    @Query("SELECT COALESCE(MAX(r.revisionNumber), 0) FROM PostRevisionJpaEntity r WHERE r.postId = :postId")
    int findMaxRevisionNumber(@Param("postId") UUID postId);

    @org.springframework.data.jpa.repository.Modifying
    @Query(value = """
            DELETE FROM post_revisions
            WHERE post_id = :postId
              AND id NOT IN (
                  SELECT id FROM post_revisions
                  WHERE post_id = :postId
                  ORDER BY revision_number DESC
                  LIMIT :keepLatest
              )
            """, nativeQuery = true)
    void pruneOldRevisions(@Param("postId") UUID postId, @Param("keepLatest") int keepLatest);
}
