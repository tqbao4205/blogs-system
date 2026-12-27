package com.blogs.engagement.newsletter.domain.repository;

import com.blogs.engagement.newsletter.domain.model.NewsletterSubscriber;
import com.blogs.engagement.newsletter.domain.model.SubscriberStatus;

import java.util.List;
import java.util.Optional;

/**
 * Port repository ở tầng domain cho entity NewsletterSubscriber.
 */
public interface NewsletterSubscriberRepository {

    /**
     * Tìm subscriber theo địa chỉ email (đã chuẩn hóa lowercase).
     */
    Optional<NewsletterSubscriber> findByEmail(String email);

    /**
     * Tìm subscriber theo confirmToken (dùng cho UC-27 xác nhận Double Opt-in).
     */
    Optional<NewsletterSubscriber> findByConfirmToken(String confirmToken);

    /**
     * Tìm subscriber theo unsubToken (dùng cho UC-29 hủy đăng ký 1-click).
     */
    Optional<NewsletterSubscriber> findByUnsubToken(String unsubToken);

    /**
     * Admin: lấy danh sách subscribers (lọc theo status nếu khác null), mới nhất trước (UC-66).
     */
    List<NewsletterSubscriber> findAllForAdmin(SubscriberStatus status);

    /**
     * Lấy từng lô subscriber đang ACTIVE theo trang để gửi campaign không tốn RAM (UC-72).
     */
    List<NewsletterSubscriber> findActiveBatch(int page, int size);

    /**
     * Lưu mới hoặc cập nhật subscriber vào database.
     */
    NewsletterSubscriber save(NewsletterSubscriber subscriber);
}
