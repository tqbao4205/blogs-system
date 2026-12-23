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
}
