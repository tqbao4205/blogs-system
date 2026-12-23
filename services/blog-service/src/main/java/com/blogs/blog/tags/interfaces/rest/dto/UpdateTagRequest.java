package com.blogs.blog.tags.interfaces.rest.dto;

import com.blogs.blog.tags.domain.model.Tag;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request body khi Admin cập nhật Tag (UC-50).
 */
public record UpdateTagRequest(
        @NotBlank(message = "Tag name is required")
        @Size(max = Tag.MAX_NAME_LENGTH, message = "Tag name must be at most 100 characters")
        String name,

        @Size(max = Tag.MAX_SLUG_LENGTH, message = "Tag slug must be at most 120 characters")
        String slug,

        @Size(max = Tag.MAX_DESCRIPTION_LENGTH, message = "Tag description must be at most 500 characters")
        String description
) {
}
