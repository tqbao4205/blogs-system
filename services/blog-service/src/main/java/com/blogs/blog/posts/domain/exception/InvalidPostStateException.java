package com.blogs.blog.posts.domain.exception;

import com.blogs.blog.shared.domain.exception.DomainException;

/**
 * Ném ra khi thực hiện thao tác không hợp lệ với trạng thái hiện tại của bài viết
 * (ví dụ: publish bài đang TRASHED, hard delete bài chưa TRASHED) (map thành HTTP 409).
 */
public class InvalidPostStateException extends DomainException {

    public InvalidPostStateException(String message) {
        super(message);
    }
}
