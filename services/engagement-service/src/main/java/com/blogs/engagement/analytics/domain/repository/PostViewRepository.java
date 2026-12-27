package com.blogs.engagement.analytics.domain.repository;

import com.blogs.engagement.analytics.domain.model.DailyPostView;
import com.blogs.engagement.analytics.domain.model.RecentCommentSummary;
import com.blogs.engagement.analytics.domain.model.TopPostView;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Repository lưu trữ và truy vấn thống kê lượt xem bài viết & chỉ số engagement (UC-69, UC-70).
 */
public interface PostViewRepository {

    /** Batch UPSERT cộng dồn lượt xem theo ngày từ Redis buffer vào post_views_daily. */
    void batchUpsertDailyViews(LocalDate date, Map<UUID, Long> counts);

    /** Lấy danh sách lượt xem theo ngày trong khoảng [from, to] (chỉ các ngày có dữ liệu). */
    List<DailyPostView> findDailyViews(LocalDate from, LocalDate to);

    /** Lấy top bài viết có lượt xem cao nhất trong khoảng [from, to]. */
    List<TopPostView> findTopPosts(LocalDate from, LocalDate to, int limit);

    /** Đếm tổng số subscriber đang ACTIVE. */
    long countActiveSubscribers();

    /** Đếm số báo cáo bình luận đang OPEN. */
    long countOpenCommentReports();

    /** Đếm tổng số bình luận chưa bị xóa. */
    long countVisibleAndHiddenComments();

    /** Lấy danh sách bình luận mới nhất (kèm author_profiles nếu có). */
    List<RecentCommentSummary> findRecentComments(int limit);
}
