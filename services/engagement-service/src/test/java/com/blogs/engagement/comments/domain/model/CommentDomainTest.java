package com.blogs.engagement.comments.domain.model;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CommentDomainTest {

    @Test
    void commentCreateUpdateAndStatusTransitions_workProperly() {
        UUID postId = UUID.randomUUID();
        UUID authorId = UUID.randomUUID();
        Instant t1 = Instant.parse("2026-12-23T10:00:00Z");
        Instant t2 = Instant.parse("2026-12-23T10:05:00Z");

        Comment root = Comment.create(postId, authorId, null, "  Hello world  ", t1);
        assertThat(root.isRoot()).isTrue();
        assertThat(root.getContent()).isEqualTo("Hello world");
        assertThat(root.getStatus()).isEqualTo(CommentStatus.VISIBLE);
        assertThat(root.getCreatedAt()).isEqualTo(t1);

        Comment reply = Comment.create(postId, authorId, root.getId(), "Nice post", t1);
        assertThat(reply.isRoot()).isFalse();
        assertThat(reply.getParentId()).isEqualTo(root.getId());

        Comment updated = root.withContent("  Updated  ", t2);
        assertThat(updated.getContent()).isEqualTo("Updated");
        assertThat(updated.getUpdatedAt()).isEqualTo(t2);

        Comment deleted = updated.withStatus(CommentStatus.DELETED, t2);
        assertThat(deleted.getStatus()).isEqualTo(CommentStatus.DELETED);

        assertThatThrownBy(() -> Comment.create(postId, authorId, null, "   ", t1))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> root.withContent("", t2))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void commentReportCreateAndReconstitute_workProperly() {
        UUID commentId = UUID.randomUUID();
        UUID reporterId = UUID.randomUUID();
        Instant now = Instant.parse("2026-12-23T10:00:00Z");

        CommentReport report = CommentReport.create(commentId, reporterId, "  Spam link  ", now);
        assertThat(report.getCommentId()).isEqualTo(commentId);
        assertThat(report.getReporterId()).isEqualTo(reporterId);
        assertThat(report.getReason()).isEqualTo("Spam link");
        assertThat(report.getStatus()).isEqualTo(ReportStatus.OPEN);
        assertThat(report.getCreatedAt()).isEqualTo(now);

        CommentReport reconstituted = CommentReport.reconstitute(
                report.getId(), commentId, reporterId, "Spam link", ReportStatus.RESOLVED, now);
        assertThat(reconstituted.getStatus()).isEqualTo(ReportStatus.RESOLVED);

        assertThatThrownBy(() -> CommentReport.create(commentId, reporterId, "  ", now))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
