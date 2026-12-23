package com.blogs.engagement.comments.application.port;

import java.util.Collection;
import java.util.Map;
import java.util.UUID;

/**
 * Port lấy thông tin hiển thị công khai (displayName, avatarUrl) của người bình luận.
 */
public interface AuthorProfilePort {

    /** Thông tin hiển thị tối giản của một người bình luận. */
    record AuthorProfile(UUID userId, String displayName, String avatarUrl) {
    }

    /**
     * Lấy map userId -> AuthorProfile cho nhiều người dùng cùng lúc (ưu tiên cache Redis).
     */
    Map<UUID, AuthorProfile> getByIds(Collection<UUID> userIds);
}
