package com.blogs.engagement.newsletter.domain.repository;

import com.blogs.engagement.newsletter.domain.model.NewsletterCampaign;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Port repository ở tầng domain cho entity NewsletterCampaign.
 */
public interface NewsletterCampaignRepository {

    /** Lưu mới hoặc cập nhật thông tin campaign. */
    NewsletterCampaign save(NewsletterCampaign campaign);

    /** Tìm campaign theo ID (dùng cho UC-68 retry). */
    Optional<NewsletterCampaign> findById(UUID id);

    /** Lấy danh sách tất cả campaign mới nhất trước (UC-67). */
    List<NewsletterCampaign> findAllOrderByCreatedAtDesc();
}
