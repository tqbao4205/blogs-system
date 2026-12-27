package com.blogs.engagement.comments.interfaces.rest;

import com.blogs.common.web.ApiResponse;
import com.blogs.engagement.comments.application.port.AuthorProfilePort;
import com.blogs.engagement.comments.application.query.CommentReportResult;
import com.blogs.engagement.comments.application.query.CommentResult;
import com.blogs.engagement.comments.application.usecase.AdminDeleteCommentUseCase;
import com.blogs.engagement.comments.application.usecase.HideCommentUseCase;
import com.blogs.engagement.comments.application.usecase.ListAdminCommentsUseCase;
import com.blogs.engagement.comments.application.usecase.ListCommentReportsUseCase;
import com.blogs.engagement.comments.application.usecase.ResolveCommentReportUseCase;
import com.blogs.engagement.comments.application.usecase.UnhideCommentUseCase;
import com.blogs.engagement.comments.domain.model.CommentStatus;
import com.blogs.engagement.comments.domain.model.ReportStatus;
import com.blogs.engagement.comments.interfaces.rest.dto.CommentReportResponse;
import com.blogs.engagement.comments.interfaces.rest.dto.CommentResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminCommentControllerTest {

    @Mock private ListAdminCommentsUseCase listAdminCommentsUseCase;
    @Mock private HideCommentUseCase hideCommentUseCase;
    @Mock private UnhideCommentUseCase unhideCommentUseCase;
    @Mock private AdminDeleteCommentUseCase adminDeleteCommentUseCase;
    @Mock private ListCommentReportsUseCase listCommentReportsUseCase;
    @Mock private ResolveCommentReportUseCase resolveCommentReportUseCase;
    @Mock private AuthorProfilePort authorProfilePort;

    @InjectMocks
    private AdminCommentController controller;

    @Test
    void adminCommentController_handlesListHideUnhideDeleteAndReports() {
        UUID commentId = UUID.randomUUID();
        UUID postId = UUID.randomUUID();
        UUID authorId = UUID.randomUUID();
        UUID missingAuthorId = UUID.randomUUID();
        UUID reportId = UUID.randomUUID();
        Instant now = Instant.now();

        CommentResult c1 = new CommentResult(
                commentId, postId, authorId, null, "Nice post", CommentStatus.VISIBLE, now, now, List.of());
        CommentResult c2 = new CommentResult(
                UUID.randomUUID(), postId, missingAuthorId, null, "Anon", CommentStatus.VISIBLE, now, now, List.of());

        when(listAdminCommentsUseCase.execute(CommentStatus.VISIBLE)).thenReturn(List.of(c1, c2));
        when(authorProfilePort.getByIds(List.of(authorId, missingAuthorId)))
                .thenReturn(Map.of(authorId, new AuthorProfilePort.AuthorProfile(authorId, "Alice", "https://a.png")));

        ResponseEntity<ApiResponse<List<CommentResponse>>> listResp = controller.listComments(CommentStatus.VISIBLE);
        assertThat(listResp.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(listResp.getBody().data()).hasSize(2);
        assertThat(listResp.getBody().data().get(0).authorName()).isEqualTo("Alice");
        assertThat(listResp.getBody().data().get(1).authorName()).isNull();

        when(hideCommentUseCase.execute(commentId)).thenReturn(c1);
        assertThat(controller.hideComment(commentId).getStatusCode()).isEqualTo(HttpStatus.OK);

        when(unhideCommentUseCase.execute(commentId)).thenReturn(c1);
        assertThat(controller.unhideComment(commentId).getStatusCode()).isEqualTo(HttpStatus.OK);

        assertThat(controller.deleteComment(commentId).getStatusCode()).isEqualTo(HttpStatus.OK);
        verify(adminDeleteCommentUseCase).execute(commentId);

        CommentReportResult report = new CommentReportResult(
                reportId, commentId, authorId, "spam", ReportStatus.OPEN, now);
        when(listCommentReportsUseCase.execute(ReportStatus.OPEN)).thenReturn(List.of(report));
        ResponseEntity<ApiResponse<List<CommentReportResponse>>> reportsResp = controller.listReports(ReportStatus.OPEN);
        assertThat(reportsResp.getBody().data()).hasSize(1);

        CommentReportResult resolved = new CommentReportResult(
                reportId, commentId, authorId, "spam", ReportStatus.RESOLVED, now);
        when(resolveCommentReportUseCase.execute(reportId, ReportStatus.RESOLVED)).thenReturn(resolved);
        ResponseEntity<ApiResponse<CommentReportResponse>> resolveResp =
                controller.resolveReport(reportId, ReportStatus.RESOLVED);
        assertThat(resolveResp.getBody().data().status()).isEqualTo(ReportStatus.RESOLVED);
    }
}
