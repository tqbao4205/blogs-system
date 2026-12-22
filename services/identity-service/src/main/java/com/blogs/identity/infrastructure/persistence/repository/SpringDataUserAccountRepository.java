package com.blogs.identity.infrastructure.persistence.repository;

import com.blogs.identity.infrastructure.persistence.entity.UserAccountJpaEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface SpringDataUserAccountRepository extends JpaRepository<UserAccountJpaEntity, UUID> {
    Optional<UserAccountJpaEntity> findByEmail(String email);
    Optional<UserAccountJpaEntity> findBySlug(String slug);
    boolean existsByEmail(String email);

    @Query("""
            SELECT u FROM UserAccountJpaEntity u
            WHERE (:status IS NULL OR u.status = :status)
              AND (:emailContains IS NULL OR LOWER(u.email) LIKE LOWER(CONCAT('%', :emailContains, '%')))
            ORDER BY u.createdAt DESC
            """)
    Page<UserAccountJpaEntity> search(
            @Param("status") String status,
            @Param("emailContains") String emailContains,
            Pageable pageable
    );
}
