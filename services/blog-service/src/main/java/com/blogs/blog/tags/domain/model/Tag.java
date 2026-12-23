package com.blogs.blog.tags.domain.model;

import com.blogs.blog.shared.domain.model.SlugUtils;

import java.time.Instant;
import java.util.UUID;

/**
 * Aggregate root đại diện cho một Tag (chủ đề phân loại bài viết).
 * Tầng Domain giữ thuần Java, không phụ thuộc JPA hay Spring.
 */
public class Tag {

    public static final int MAX_NAME_LENGTH = 100;
    public static final int MAX_SLUG_LENGTH = 120;
    public static final int MAX_DESCRIPTION_LENGTH = 500;

    private final UUID id;
    private String name;
    private String slug;
    private String description;
    private final Instant createdAt;
    private Instant updatedAt;

    public Tag(UUID id, String name, String slug, String description, Instant createdAt, Instant updatedAt) {
        this.id = id;
        this.name = name;
        this.slug = slug;
        this.description = description;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    /**
     * Tạo Tag mới (UC-49). Nếu rawSlug để trống thì tự sinh từ name.
     */
    public static Tag create(String rawName, String rawSlug, String rawDescription, Instant now) {
        String validName = validateName(rawName);
        String validSlug = resolveAndValidateSlug(rawSlug, validName);
        String validDescription = validateDescription(rawDescription);
        return new Tag(UUID.randomUUID(), validName, validSlug, validDescription, now, now);
    }

    /**
     * Cập nhật thông tin Tag (UC-50).
     */
    public void update(String rawName, String rawSlug, String rawDescription, Instant now) {
        String validName = validateName(rawName);
        String validSlug = resolveAndValidateSlug(rawSlug, validName);
        String validDescription = validateDescription(rawDescription);
        this.name = validName;
        this.slug = validSlug;
        this.description = validDescription;
        this.updatedAt = now;
    }

    private static String validateName(String rawName) {
        if (rawName == null || rawName.isBlank()) {
            throw new IllegalArgumentException("Tag name is required");
        }
        String trimmed = rawName.trim();
        if (trimmed.length() > MAX_NAME_LENGTH) {
            throw new IllegalArgumentException("Tag name must be at most " + MAX_NAME_LENGTH + " characters");
        }
        return trimmed;
    }

    private static String resolveAndValidateSlug(String rawSlug, String fallbackName) {
        String source = (rawSlug == null || rawSlug.isBlank()) ? fallbackName : rawSlug;
        String slug = SlugUtils.toSlug(source);
        if (slug.isBlank()) {
            throw new IllegalArgumentException("Tag slug cannot be empty");
        }
        if (slug.length() > MAX_SLUG_LENGTH) {
            throw new IllegalArgumentException("Tag slug must be at most " + MAX_SLUG_LENGTH + " characters");
        }
        return slug;
    }

    private static String validateDescription(String rawDescription) {
        if (rawDescription == null || rawDescription.isBlank()) {
            return null;
        }
        String trimmed = rawDescription.trim();
        if (trimmed.length() > MAX_DESCRIPTION_LENGTH) {
            throw new IllegalArgumentException(
                    "Tag description must be at most " + MAX_DESCRIPTION_LENGTH + " characters"
            );
        }
        return trimmed;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getSlug() {
        return slug;
    }

    public String getDescription() {
        return description;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
