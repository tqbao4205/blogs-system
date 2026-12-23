package com.blogs.engagement.comments.infrastructure;

import com.blogs.engagement.comments.application.port.CommentEventType;
import com.blogs.engagement.comments.application.query.CommentResult;
import com.blogs.engagement.comments.domain.model.Comment;
import com.blogs.engagement.comments.domain.model.CommentReport;
import com.blogs.engagement.comments.domain.model.CommentStatus;
import com.blogs.engagement.comments.domain.model.ReportStatus;
import com.blogs.engagement.comments.infrastructure.persistence.adapter.CommentReportRepositoryAdapter;
import com.blogs.engagement.comments.infrastructure.persistence.adapter.CommentRepositoryAdapter;
import com.blogs.engagement.comments.infrastructure.persistence.entity.CommentJpaEntity;
import com.blogs.engagement.comments.infrastructure.persistence.entity.CommentReportJpaEntity;
import com.blogs.engagement.comments.infrastructure.persistence.repository.SpringDataCommentReportRepository;
import com.blogs.engagement.comments.infrastructure.persistence.repository.SpringDataCommentRepository;
import com.blogs.engagement.comments.infrastructure.websocket.StompCommentEventPublisher;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CommentInfraAndWsTest {

    @Mock
    private SpringDataCommentRepository commentRepo;
    @Mock
    private SpringDataCommentReportRepository reportRepo;
    @Mock
    private SimpMessagingTemplate messagingTemplate;

    @Test
    void commentRepositoryAdapter_mapsFindSaveAndList() {
        CommentRepositoryAdapter adapter = new CommentRepositoryAdapter(commentRepo);
        UUID id = UUID.randomUUID();
        UUID postId = UUID.randomUUID();
        UUID authorId = UUID.randomUUID();
        Instant now = Instant.now();
        CommentJpaEntity entity = new CommentJpaEntity(id, postId, authorId, null, "Hi", CommentStatus.VISIBLE, now, now);

        when(commentRepo.findByPostIdAndStatusOrderByCreatedAtAsc(postId, CommentStatus.VISIBLE)).thenReturn(List.of(entity));
        when(commentRepo.findById(id)).thenReturn(Optional.of(entity));
        when(commentRepo.save(any(CommentJpaEntity.class))).thenReturn(entity);

        assertThat(adapter.findVisibleByPostId(postId)).hasSize(1);
        assertThat(adapter.findById(id)).isPresent();
        assertThat(adapter.save(Comment.reconstitute(id, postId, authorId, null, "Hi", CommentStatus.VISIBLE, now, now)).getId())
                .isEqualTo(id);
    }

    @Test
    void commentReportRepositoryAdapter_savesAndMaps() {
        CommentReportRepositoryAdapter adapter = new CommentReportRepositoryAdapter(reportRepo);
        UUID commentId = UUID.randomUUID();
        UUID reporterId = UUID.randomUUID();
        Instant now = Instant.now();
        CommentReport report = CommentReport.create(commentId, reporterId, "Spam", now);
        CommentReportJpaEntity entity = new CommentReportJpaEntity(report.getId(), commentId, reporterId, "Spam", ReportStatus.OPEN, now);

        when(reportRepo.save(any(CommentReportJpaEntity.class))).thenReturn(entity);

        CommentReport saved = adapter.save(report);
        assertThat(saved.getId()).isEqualTo(report.getId());
        assertThat(saved.getStatus()).isEqualTo(ReportStatus.OPEN);
    }

    @Test
    void stompCommentEventPublisher_sendsToPostTopic() {
        StompCommentEventPublisher publisher = new StompCommentEventPublisher(messagingTemplate);
        UUID postId = UUID.randomUUID();
        CommentResult result = new CommentResult(
                UUID.randomUUID(), postId, UUID.randomUUID(), null, "Hello",
                CommentStatus.VISIBLE, Instant.now(), Instant.now(), List.of());

        publisher.publish(CommentEventType.CREATED, result);

        verify(messagingTemplate).convertAndSend(
                eq("/topic/posts/" + postId + "/comments"),
                any(StompCommentEventPublisher.CommentRealtimeEvent.class)
        );
    }
}
