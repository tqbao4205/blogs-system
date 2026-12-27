package com.blogs.engagement.newsletter.domain.repository;

import com.blogs.engagement.newsletter.domain.model.NewsletterSubscriber;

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
     * Lưu mới hoặc cập nhật subscriber vào database.
     */
    NewsletterSubscriber save(NewsletterSubscriber subscriber);
}
