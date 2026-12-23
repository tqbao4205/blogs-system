package com.blogs.blog.tags.domain.exception;

import com.blogs.blog.shared.domain.exception.DomainException;

/**
 * Ném ra khi không tìm thấy Tag theo id hoặc slug (map thành HTTP 404).
 */
public class TagNotFoundException extends DomainException {

    public TagNotFoundException(String identifier) {
        super("Tag not found: " + identifier);
    }
}
