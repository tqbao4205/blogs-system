package com.blogs.blog.posts.domain.exception;

import com.blogs.blog.shared.domain.exception.DomainException;

/**
 * Ném ra khi slug bài viết bị trùng với một bài viết khác (map thành HTTP 409).
 */
public class PostSlugAlreadyExistsException extends DomainException {

    public PostSlugAlreadyExistsException(String slug) {
        super("Post slug already exists: " + slug);
    }
}
