package com.blogs.blog.domain.exception;

/**
 * Ném ra khi tạo hoặc cập nhật Tag bị trùng name hoặc slug (map thành HTTP 409).
 */
public class TagAlreadyExistsException extends DomainException {

    public TagAlreadyExistsException(String message) {
        super(message);
    }
}
