package com.blogs.engagement.comments.infrastructure.persistence.repository;

import com.blogs.engagement.comments.infrastructure.persistence.entity.AuthorProfileJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.UUID;

/**
 * Spring Data JPA repository cho bảng read-model author_profiles.
 */
public interface SpringDataAuthorProfileRepository extends JpaRepository<AuthorProfileJpaEntity, UUID> {

    /**
     * UPSERT idempotent: chỉ cập nhật khi event mới có updated_at >= bản ghi hiện tại,
     * tránh trường hợp event cũ bị retry/replay ghi đè dữ liệu mới hơn.
     */
    @Modifying
    @Query(value = """
            INSERT INTO author_profiles (user_id, display_name, avatar_url, updated_at)
            VALUES (:userId, :displayName, :avatarUrl, :updatedAt)
            ON CONFLICT (user_id) DO UPDATE SET
                display_name = EXCLUDED.display_name,
                avatar_url   = EXCLUDED.avatar_url,
                updated_at   = EXCLUDED.updated_at
            WHERE EXCLUDED.updated_at >= author_profiles.updated_at
            """, nativeQuery = true)
    int upsertIfNewer(
            @Param("userId") UUID userId,
            @Param("displayName") String displayName,
            @Param("avatarUrl") String avatarUrl,
            @Param("updatedAt") Instant updatedAt
    );
}
