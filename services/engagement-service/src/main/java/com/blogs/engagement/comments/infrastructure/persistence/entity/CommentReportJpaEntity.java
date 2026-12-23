package com.blogs.engagement.comments.infrastructure.persistence.entity;

import com.blogs.engagement.comments.domain.model.ReportStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

/**
 * JPA Entity ánh xạ với bảng comment_reports trong engagement_db.
 */
@Entity
@Table(name = "comment_reports")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CommentReportJpaEntity {

    /** Khóa chính định danh báo cáo. */
    @Id
    @Column(name = "id", nullable = false)
    private UUID id;

    /** ID bình luận bị báo cáo. */
    @Column(name = "comment_id", nullable = false)
    private UUID commentId;

    /** ID người dùng gửi báo cáo. */
    @Column(name = "reporter_id", nullable = false)
    private UUID reporterId;

    /** Lý do báo cáo vi phạm. */
    @Column(name = "reason", nullable = false, length = 500)
    private String reason;

    /** Trạng thái xử lý: OPEN | RESOLVED | DISMISSED. */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private ReportStatus status;

    /** Thời điểm gửi báo cáo. */
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
}
