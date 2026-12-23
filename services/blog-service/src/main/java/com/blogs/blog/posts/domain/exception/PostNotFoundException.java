package com.blogs.blog.posts.domain.exception;

import com.blogs.blog.shared.domain.exception.DomainException;

/**
 * Ném ra khi không tìm thấy bài viết theo id hoặc slug (map thành HTTP 404).
 */
public class PostNotFoundException extends DomainException {

    public PostNotFoundException(String identifier) {
        super("Post not found: " + identifier);
    }
}
