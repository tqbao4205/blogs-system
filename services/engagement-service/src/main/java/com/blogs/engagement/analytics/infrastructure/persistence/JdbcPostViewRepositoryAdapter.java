package com.blogs.engagement.analytics.infrastructure.persistence;

import com.blogs.engagement.analytics.domain.model.DailyPostView;
import com.blogs.engagement.analytics.domain.model.RecentCommentSummary;
import com.blogs.engagement.analytics.domain.model.TopPostView;
import com.blogs.engagement.analytics.domain.repository.PostViewRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Date;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Adapter JDBC thực thi batch UPSERT lượt xem theo ngày và truy vấn tổng hợp cho Dashboard (UC-69, UC-70).
 */
@Repository
@RequiredArgsConstructor
public class JdbcPostViewRepositoryAdapter implements PostViewRepository {

    private final JdbcTemplate jdbcTemplate;

    @Override
    public void batchUpsertDailyViews(LocalDate date, Map<UUID, Long> counts) {
        if (counts == null || counts.isEmpty()) {
            return;
        }
        String sql = """
                INSERT INTO post_views_daily (post_id, viewed_date, view_count, updated_at)
                VALUES (?, ?, ?, NOW())
                ON CONFLICT (post_id, viewed_date)
                DO UPDATE SET view_count = post_views_daily.view_count + EXCLUDED.view_count,
                              updated_at = NOW()
                """;
        List<Object[]> batchArgs = new ArrayList<>(counts.size());
        Date sqlDate = Date.valueOf(date);
        counts.forEach((postId, count) -> batchArgs.add(new Object[]{postId, sqlDate, count}));
        jdbcTemplate.batchUpdate(sql, batchArgs);
    }

    @Override
    public List<DailyPostView> findDailyViews(LocalDate from, LocalDate to) {
        String sql = """
                SELECT viewed_date, COALESCE(SUM(view_count), 0) AS total_views
                FROM post_views_daily
                WHERE viewed_date BETWEEN ? AND ?
                GROUP BY viewed_date
                ORDER BY viewed_date ASC
                """;
        return jdbcTemplate.query(
                sql,
                (rs, rowNum) -> new DailyPostView(rs.getDate("viewed_date").toLocalDate(), rs.getLong("total_views")),
                Date.valueOf(from),
                Date.valueOf(to)
        );
    }

    @Override
    public List<TopPostView> findTopPosts(LocalDate from, LocalDate to, int limit) {
        String sql = """
                SELECT post_id, COALESCE(SUM(view_count), 0) AS total_views
                FROM post_views_daily
                WHERE viewed_date BETWEEN ? AND ?
                GROUP BY post_id
                ORDER BY total_views DESC
                LIMIT ?
                """;
        return jdbcTemplate.query(
                sql,
                (rs, rowNum) -> new TopPostView(UUID.fromString(rs.getString("post_id")), rs.getLong("total_views")),
                Date.valueOf(from),
                Date.valueOf(to),
                limit
        );
    }

    @Override
    public long countActiveSubscribers() {
        Long count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM newsletter_subscribers WHERE status = 'ACTIVE'",
                Long.class
        );
        return count == null ? 0L : count;
    }

    @Override
    public long countOpenCommentReports() {
        Long count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM comment_reports WHERE status = 'OPEN'",
                Long.class
        );
        return count == null ? 0L : count;
    }

    @Override
    public long countVisibleAndHiddenComments() {
        Long count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM comments WHERE status <> 'DELETED'",
                Long.class
        );
        return count == null ? 0L : count;
    }

    @Override
    public List<RecentCommentSummary> findRecentComments(int limit) {
        String sql = """
                SELECT c.id, c.post_id, c.author_id, ap.display_name, c.content, c.status, c.created_at
                FROM comments c
                LEFT JOIN author_profiles ap ON ap.user_id = c.author_id
                WHERE c.status <> 'DELETED'
                ORDER BY c.created_at DESC
                LIMIT ?
                """;
        return jdbcTemplate.query(
                sql,
                (rs, rowNum) -> {
                    Timestamp ts = rs.getTimestamp("created_at");
                    return new RecentCommentSummary(
                            UUID.fromString(rs.getString("id")),
                            UUID.fromString(rs.getString("post_id")),
                            UUID.fromString(rs.getString("author_id")),
                            rs.getString("display_name"),
                            rs.getString("content"),
                            rs.getString("status"),
                            ts != null ? ts.toInstant() : null
                    );
                },
                limit
        );
    }
}
