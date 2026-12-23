package com.blogs.engagement.comments.interfaces.rest;

import com.blogs.common.web.ApiResponse;
import com.blogs.engagement.comments.application.port.AuthorProfilePort;
import com.blogs.engagement.comments.application.query.CommentReportResult;
import com.blogs.engagement.comments.application.query.CommentResult;
import com.blogs.engagement.comments.application.usecase.CreateCommentUseCase;
import com.blogs.engagement.comments.application.usecase.DeleteCommentUseCase;
import com.blogs.engagement.comments.application.usecase.ListPostCommentsUseCase;
import com.blogs.engagement.comments.application.usecase.ReportCommentUseCase;
import com.blogs.engagement.comments.application.usecase.UpdateCommentUseCase;
import com.blogs.engagement.comments.domain.model.CommentStatus;
import com.blogs.engagement.comments.domain.model.ReportStatus;
import com.blogs.engagement.comments.domain.repository.CommentReportRepository;
import com.blogs.engagement.comments.interfaces.rest.dto.CommentReportResponse;
import com.blogs.engagement.comments.interfaces.rest.dto.CommentResponse;
import com.blogs.engagement.comments.interfaces.rest.dto.CreateCommentRequest;
import com.blogs.engagement.comments.interfaces.rest.dto.ReportCommentRequest;
import com.blogs.engagement.comments.interfaces.rest.dto.UpdateCommentRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.jwt.Jwt;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CommentControllerTest {

    @Mock
    private ListPostCommentsUseCase listPostCommentsUseCase;
    @Mock
    private CreateCommentUseCase createCommentUseCase;
    @Mock
    private UpdateCommentUseCase updateCommentUseCase;
    @Mock
    private DeleteCommentUseCase deleteCommentUseCase;
    @Mock
    private ReportCommentUseCase reportCommentUseCase;
    @Mock
    private AuthorProfilePort authorProfilePort;
    @Mock
    private CommentReportRepository commentReportRepository;

    private Jwt jwtFor(UUID userId) {
        return Jwt.withTokenValue("token")
                .header("alg", "none")
                .subject(userId.toString())
                .build();
    }

    @Test
    void allReaderCommentEndpoints_returnExpectedResponses() {
        CommentController controller = new CommentController(
                listPostCommentsUseCase,
                createCommentUseCase,
                updateCommentUseCase,
                deleteCommentUseCase,
                reportCommentUseCase,
                authorProfilePort,
                commentReportRepository
        );

        UUID postId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        UUID commentId = UUID.randomUUID();
        Instant now = Instant.now();
        Jwt jwt = jwtFor(userId);
        CommentResult comment = new CommentResult(commentId, postId, userId, null, "Hello", CommentStatus.VISIBLE, now, now, List.of());
        CommentReportResult report = new CommentReportResult(UUID.randomUUID(), commentId, userId, "Spam", ReportStatus.OPEN, now);

        when(listPostCommentsUseCase.execute(postId)).thenReturn(List.of(comment));
        when(authorProfilePort.getByIds(List.of(userId))).thenReturn(
                java.util.Map.of(userId, new AuthorProfilePort.AuthorProfile(userId, "Alice", null))
        );
        when(createCommentUseCase.execute(postId, userId, null, "Hello")).thenReturn(comment);
        when(updateCommentUseCase.execute(commentId, userId, "Updated")).thenReturn(comment);
        when(reportCommentUseCase.execute(commentId, userId, "Spam")).thenReturn(report);

        ResponseEntity<ApiResponse<List<CommentResponse>>> listed = controller.listPostComments(postId);
        assertThat(listed.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(listed.getBody().data()).hasSize(1);

        ResponseEntity<ApiResponse<CommentResponse>> created = controller.createComment(jwt, new CreateCommentRequest(postId, null, "Hello"));
        assertThat(created.getStatusCode()).isEqualTo(HttpStatus.CREATED);

        ResponseEntity<ApiResponse<CommentResponse>> updated = controller.updateComment(jwt, commentId, new UpdateCommentRequest("Updated"));
        assertThat(updated.getStatusCode()).isEqualTo(HttpStatus.OK);

        ResponseEntity<ApiResponse<Void>> deleted = controller.deleteComment(jwt, commentId);
        assertThat(deleted.getStatusCode()).isEqualTo(HttpStatus.OK);
        verify(deleteCommentUseCase).execute(commentId, userId);

        ResponseEntity<ApiResponse<CommentReportResponse>> reported = controller.reportComment(jwt, commentId, new ReportCommentRequest("Spam"));
        assertThat(reported.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(reported.getBody().data().status()).isEqualTo(ReportStatus.OPEN);
    }
}
