package com.blogs.blog.posts.domain.model;

/**
 * Các trạng thái vòng đời của một bài viết (Post).
 * Luồng chuyển trạng thái chính:
 * - DRAFT -> SCHEDULED (UC-35) hoặc PUBLISHED (UC-34) hoặc TRASHED (UC-37)
 * - SCHEDULED -> PUBLISHED (UC-34 / UC-71) hoặc DRAFT (UC-36) hoặc TRASHED (UC-37)
 * - PUBLISHED -> DRAFT (UC-36) hoặc TRASHED (UC-37)
 * - TRASHED -> DRAFT (UC-37a) hoặc xóa vĩnh viễn (UC-37b)
 */
public enum PostStatus {
    DRAFT,
    SCHEDULED,
    PUBLISHED,
    TRASHED
}
