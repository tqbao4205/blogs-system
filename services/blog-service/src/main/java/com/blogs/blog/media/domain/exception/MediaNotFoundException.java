package com.blogs.blog.media.domain.exception;

import com.blogs.blog.shared.domain.exception.DomainException;

/**
 * Ném ra khi không tìm thấy file media theo id (map thành HTTP 404).
 */
public class MediaNotFoundException extends DomainException {

    public MediaNotFoundException(String id) {
        super("Media asset not found: " + id);
    }
}
