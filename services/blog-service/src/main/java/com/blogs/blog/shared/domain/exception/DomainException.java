package com.blogs.blog.shared.domain.exception;

/**
 * Base exception cho mọi lỗi nghiệp vụ trong domain của blog-service.
 */
public abstract class DomainException extends RuntimeException {

    protected DomainException(String message) {
        super(message);
    }
}
