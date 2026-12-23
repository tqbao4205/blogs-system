package com.blogs.engagement.comments.application.usecase;

import com.blogs.engagement.comments.application.port.CommentEventPublisher;
import com.blogs.engagement.comments.application.port.CommentEventType;
import com.blogs.engagement.comments.application.query.CommentReportResult;
import com.blogs.engagement.comments.application.query.CommentResult;
import com.blogs.engagement.comments.domain.model.Comment;
import com.blogs.engagement.comments.domain.model.CommentReport;
import com.blogs.engagement.comments.domain.model.CommentStatus;
import com.blogs.engagement.comments.domain.model.ReportStatus;
import com.blogs.engagement.comments.domain.repository.CommentReportRepository;
import com.blogs.engagement.comments.domain.repository.CommentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CommentUseCasesTest {

    @Mock
    private CommentRepository commentRepository;
    @Mock
    private CommentReportRepository commentReportRepository;
    @Mock
    private CommentEventPublisher eventPublisher;

    @Test
    void listPostComments_groupsIntoTwoLevels() {
        ListPostCommentsUseCase useCase = new ListPostCommentsUseCase(commentRepository);
        UUID postId = UUID.randomUUID();
        UUID authorId = UUID.randomUUID();
        Instant now = Instant.now();

        Comment root1 = Comment.create(postId, authorId, null, "Root 1", now);
        Comment reply1 = Comment.create(postId, authorId, root1.getId(), "Reply 1", now);
        Comment root2 = Comment.create(postId, authorId, null, "Root 2", now);

        when(commentRepository.findVisibleByPostId(postId)).thenReturn(List.of(root1, reply1, root2));

        List<CommentResult> tree = useCase.execute(postId);
        assertThat(tree).hasSize(2);
        assertThat(tree.get(0).replies()).hasSize(1);
        assertThat(tree.get(0).replies().get(0).content()).isEqualTo("Reply 1");
        assertThat(tree.get(1).replies()).isEmpty();
    }

    @Test
    void createComment_createsRootAndReplyAndRejectsInvalidParent() {
        CreateCommentUseCase useCase = new CreateCommentUseCase(commentRepository, eventPublisher);
        UUID postId = UUID.randomUUID();
        UUID otherPostId = UUID.randomUUID();
        UUID authorId = UUID.randomUUID();
        Instant now = Instant.now();

        when(commentRepository.save(any(Comment.class))).thenAnswer(inv -> inv.getArgument(0));

        CommentResult root = useCase.execute(postId, authorId, null, "Hello");
        assertThat(root.parentId()).isNull();
        verify(eventPublisher).publish(eq(CommentEventType.CREATED), any(CommentResult.class));

        Comment parent = Comment.reconstitute(UUID.randomUUID(), postId, authorId, null, "Parent", CommentStatus.VISIBLE, now, now);
        when(commentRepository.findById(parent.getId())).thenReturn(Optional.of(parent));
        CommentResult reply = useCase.execute(postId, authorId, parent.getId(), "Reply");
        assertThat(reply.parentId()).isEqualTo(parent.getId());

        UUID missingId = UUID.randomUUID();
        when(commentRepository.findById(missingId)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> useCase.execute(postId, authorId, missingId, "x"))
                .isInstanceOf(IllegalArgumentException.class);

        Comment wrongPost = Comment.reconstitute(UUID.randomUUID(), otherPostId, authorId, null, "Other", CommentStatus.VISIBLE, now, now);
        when(commentRepository.findById(wrongPost.getId())).thenReturn(Optional.of(wrongPost));
        assertThatThrownBy(() -> useCase.execute(postId, authorId, wrongPost.getId(), "x"))
                .isInstanceOf(IllegalArgumentException.class);

        Comment level2Parent = Comment.reconstitute(UUID.randomUUID(), postId, authorId, parent.getId(), "L2", CommentStatus.VISIBLE, now, now);
        when(commentRepository.findById(level2Parent.getId())).thenReturn(Optional.of(level2Parent));
        assertThatThrownBy(() -> useCase.execute(postId, authorId, level2Parent.getId(), "x"))
                .isInstanceOf(IllegalArgumentException.class);

        Comment hiddenParent = Comment.reconstitute(UUID.randomUUID(), postId, authorId, null, "Hidden", CommentStatus.HIDDEN, now, now);
        when(commentRepository.findById(hiddenParent.getId())).thenReturn(Optional.of(hiddenParent));
        assertThatThrownBy(() -> useCase.execute(postId, authorId, hiddenParent.getId(), "x"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void updateComment_updatesOwnVisibleCommentAndRejectsOthers() {
        UpdateCommentUseCase useCase = new UpdateCommentUseCase(commentRepository, eventPublisher);
        UUID postId = UUID.randomUUID();
        UUID authorId = UUID.randomUUID();
        UUID otherUser = UUID.randomUUID();
        Instant now = Instant.now();

        Comment comment = Comment.reconstitute(UUID.randomUUID(), postId, authorId, null, "Old", CommentStatus.VISIBLE, now, now);
        when(commentRepository.findById(comment.getId())).thenReturn(Optional.of(comment));
        when(commentRepository.save(any(Comment.class))).thenAnswer(inv -> inv.getArgument(0));

        CommentResult updated = useCase.execute(comment.getId(), authorId, "New");
        assertThat(updated.content()).isEqualTo("New");
        verify(eventPublisher).publish(eq(CommentEventType.UPDATED), any(CommentResult.class));

        assertThatThrownBy(() -> useCase.execute(comment.getId(), otherUser, "Hack"))
                .isInstanceOf(IllegalArgumentException.class);

        Comment deleted = comment.withStatus(CommentStatus.DELETED, now);
        when(commentRepository.findById(deleted.getId())).thenReturn(Optional.of(deleted));
        assertThatThrownBy(() -> useCase.execute(deleted.getId(), authorId, "Nope"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void deleteComment_softDeletesIdempotentlyAndRejectsOthers() {
        DeleteCommentUseCase useCase = new DeleteCommentUseCase(commentRepository, eventPublisher);
        UUID postId = UUID.randomUUID();
        UUID authorId = UUID.randomUUID();
        UUID otherUser = UUID.randomUUID();
        Instant now = Instant.now();

        Comment comment = Comment.reconstitute(UUID.randomUUID(), postId, authorId, null, "Hi", CommentStatus.VISIBLE, now, now);
        when(commentRepository.findById(comment.getId())).thenReturn(Optional.of(comment));
        when(commentRepository.save(any(Comment.class))).thenAnswer(inv -> inv.getArgument(0));

        useCase.execute(comment.getId(), authorId);
        verify(eventPublisher).publish(eq(CommentEventType.DELETED), any(CommentResult.class));

        assertThatThrownBy(() -> useCase.execute(comment.getId(), otherUser))
                .isInstanceOf(IllegalArgumentException.class);

        Comment alreadyDeleted = comment.withStatus(CommentStatus.DELETED, now);
        when(commentRepository.findById(alreadyDeleted.getId())).thenReturn(Optional.of(alreadyDeleted));
        useCase.execute(alreadyDeleted.getId(), authorId);
        verify(commentRepository, never()).save(alreadyDeleted);
    }

    @Test
    void reportComment_savesOpenReportAndRejectsMissingComment() {
        ReportCommentUseCase useCase = new ReportCommentUseCase(commentRepository, commentReportRepository);
        UUID postId = UUID.randomUUID();
        UUID authorId = UUID.randomUUID();
        UUID reporterId = UUID.randomUUID();
        Instant now = Instant.now();

        Comment comment = Comment.reconstitute(UUID.randomUUID(), postId, authorId, null, "Bad", CommentStatus.VISIBLE, now, now);
        when(commentRepository.findById(comment.getId())).thenReturn(Optional.of(comment));
        when(commentReportRepository.save(any(CommentReport.class))).thenAnswer(inv -> inv.getArgument(0));

        CommentReportResult report = useCase.execute(comment.getId(), reporterId, "Spam");
        assertThat(report.status()).isEqualTo(ReportStatus.OPEN);
        assertThat(report.reason()).isEqualTo("Spam");

        assertThatThrownBy(() -> useCase.execute(comment.getId(), authorId, "Self report"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("own comment");

        UUID missingId = UUID.randomUUID();
        when(commentRepository.findById(missingId)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> useCase.execute(missingId, reporterId, "Spam"))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
