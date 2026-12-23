package com.blogs.blog.posts.domain.repository;

import com.blogs.blog.posts.domain.model.Post;
import com.blogs.blog.posts.domain.model.PostStatus;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Port (interface) truy xuất dữ liệu Post ở tầng Domain.
 * Implementation thực tế (JPA adapter) nằm ở tầng Infrastructure.
 */
public interface PostRepository {

    Post save(Post post);

    Optional<Post> findById(UUID id);

    Optional<Post> findBySlug(String slug);

    boolean existsBySlug(String slug);

    boolean existsBySlugAndIdNot(String slug, UUID excludeId);

    void deleteById(UUID id);

    /**
     * Lấy danh sách bài viết cho Admin (UC-30) lọc theo trạng thái, tag, từ khóa và phân trang.
     */
    List<Post> findAllForAdmin(PostStatus status, UUID tagId, String query, int page, int limit);

    long countForAdmin(PostStatus status, UUID tagId, String query);

    /**
     * Tìm các bài viết hẹn giờ đã đến hạn xuất bản (UC-71).
     */
    List<Post> findDueScheduledPosts(Instant now);

    /**
     * UC-01 & UC-03: Lấy danh sách bài viết công khai đã xuất bản (PUBLISHED).
     */
    List<Post> findPublicPosts(UUID tagId, Boolean featured, int page, int limit);

    long countPublicPosts(UUID tagId, Boolean featured);

    /**
     * UC-06: Tìm kiếm bài viết PUBLISHED bằng PostgreSQL Full-Text Search.
     */
    List<Post> searchPublicPosts(String query, int page, int limit);
}
