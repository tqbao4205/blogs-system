package com.blogs.blog.domain.exception;

/**
 * Ném ra khi không tìm thấy Tag theo id hoặc slug (map thành HTTP 404).
 */
public class TagNotFoundException extends RuntimeException {

    public TagNotFoundException(String identifier) {
        super("Tag not found: " + identifier);
    }
}
