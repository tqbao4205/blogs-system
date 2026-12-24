package com.blogs.engagement.comments.infrastructure;

import com.blogs.engagement.comments.application.port.AuthorProfilePort.AuthorProfile;
import com.blogs.engagement.comments.infrastructure.messaging.UserProfileEventListener;
import com.blogs.engagement.comments.infrastructure.persistence.adapter.JpaAuthorProfileAdapter;
import com.blogs.engagement.comments.infrastructure.persistence.entity.AuthorProfileJpaEntity;
import com.blogs.engagement.comments.infrastructure.persistence.repository.SpringDataAuthorProfileRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthorProfileSyncTest {

    @Mock
    private SpringDataAuthorProfileRepository repository;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void listener_upsertsProfileUpdatedEvent() {
        UserProfileEventListener listener = new UserProfileEventListener(repository, objectMapper);
        UUID userId = UUID.randomUUID();
        Instant occurredAt = Instant.parse("2026-12-24T08:00:00Z");
        String payload = String.format(
                "{\"eventType\":\"PROFILE_UPDATED\",\"payload\":{\"userId\":\"%s\",\"displayName\":\"Bao\",\"avatarUrl\":\"https://img/a.png\",\"occurredAt\":\"%s\"}}",
                userId, occurredAt
        );

        when(repository.upsertIfNewer(userId, "Bao", "https://img/a.png", occurredAt)).thenReturn(1);

        listener.onUserEvent(payload);

        verify(repository).upsertIfNewer(userId, "Bao", "https://img/a.png", occurredAt);
    }

    @Test
    void listener_ignoresNonProfileUpdatedEvents() {
        UserProfileEventListener listener = new UserProfileEventListener(repository, objectMapper);
        listener.onUserEvent("{\"eventType\":\"USER_SUSPENDED\",\"payload\":{}}");
        verify(repository, never()).upsertIfNewer(any(), any(), any(), any());
    }

    @Test
    void jpaAdapter_returnsMappedProfilesAndHandlesEmptyInput() {
        JpaAuthorProfileAdapter adapter = new JpaAuthorProfileAdapter(repository);
        assertThat(adapter.getByIds(List.of())).isEmpty();

        UUID userId = UUID.randomUUID();
        AuthorProfileJpaEntity entity = new AuthorProfileJpaEntity(userId, "Bao", "https://img/a.png", Instant.now());
        when(repository.findAllById(List.of(userId))).thenReturn(List.of(entity));

        Map<UUID, AuthorProfile> result = adapter.getByIds(List.of(userId));
        assertThat(result).containsKey(userId);
        assertThat(result.get(userId).displayName()).isEqualTo("Bao");
        assertThat(result.get(userId).avatarUrl()).isEqualTo("https://img/a.png");
    }
}
