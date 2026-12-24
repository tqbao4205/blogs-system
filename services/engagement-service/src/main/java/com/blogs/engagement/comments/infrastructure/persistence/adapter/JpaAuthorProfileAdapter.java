package com.blogs.engagement.comments.infrastructure.persistence.adapter;

import com.blogs.engagement.comments.application.port.AuthorProfilePort;
import com.blogs.engagement.comments.infrastructure.persistence.repository.SpringDataAuthorProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Adapter đọc 100% từ bảng replica nội bộ author_profiles trong engagement_db.
 * Không phụ thuộc HTTP sang identity-service hay Redis cache khi đọc bình luận.
 */
@Primary
@Component
@RequiredArgsConstructor
public class JpaAuthorProfileAdapter implements AuthorProfilePort {

    private final SpringDataAuthorProfileRepository authorProfileRepository;

    @Override
    public Map<UUID, AuthorProfile> getByIds(Collection<UUID> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return Map.of();
        }
        return authorProfileRepository.findAllById(userIds).stream()
                .collect(Collectors.toMap(
                        e -> e.getUserId(),
                        e -> new AuthorProfile(e.getUserId(), e.getDisplayName(), e.getAvatarUrl()),
                        (a, b) -> a
                ));
    }
}
