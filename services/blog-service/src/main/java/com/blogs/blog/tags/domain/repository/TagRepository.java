package com.blogs.blog.tags.domain.repository;

import com.blogs.blog.tags.domain.model.Tag;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Port (interface) truy xuất dữ liệu Tag ở tầng Domain.
 * Implementation thực tế (JPA adapter) nằm ở tầng Infrastructure.
 */
public interface TagRepository {

    Tag save(Tag tag);

    Optional<Tag> findById(UUID id);

    Optional<Tag> findBySlug(String slug);

    boolean existsBySlug(String slug);

    boolean existsBySlugAndIdNot(String slug, UUID excludeId);

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, UUID excludeId);

    void deleteById(UUID id);

    /**
     * Lấy danh sách tag cho Admin (UC-48) kèm số lượng bài viết đang gắn tag.
     */
    List<TagWithPostCount> findAllForAdmin(String query, String sort, int page, int limit);

    long countForAdmin(String query);

    /**
     * Lấy danh sách tag công khai (chỉ tag có >= 1 bài viết PUBLISHED).
     */
    List<TagWithPostCount> findPublicTagsWithPostCount();

    /**
     * Kết quả đọc nhẹ gồm Tag và số lượng bài viết tương ứng.
     */
    record TagWithPostCount(Tag tag, long postCount) {
    }
}
