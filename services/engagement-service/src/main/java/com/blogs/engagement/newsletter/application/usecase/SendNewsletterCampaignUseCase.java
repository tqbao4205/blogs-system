package com.blogs.engagement.newsletter.application.usecase;

import com.blogs.engagement.newsletter.application.query.CampaignResult;
import com.blogs.engagement.newsletter.domain.model.NewsletterCampaign;
import com.blogs.engagement.newsletter.domain.repository.NewsletterCampaignRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

/**
 * UC-72: Tạo và gửi chiến dịch Newsletter theo từng lô (batch 50 email) cho toàn bộ subscriber ACTIVE.
 * Có thể được kích hoạt thủ công bởi Admin hoặc tự động khi blog-service publish bài mới.
 */
@Service
@RequiredArgsConstructor
public class SendNewsletterCampaignUseCase {

    /** Repository lưu trữ campaign. */
    private final NewsletterCampaignRepository campaignRepository;
    /** Helper chia lô 50 subscriber ACTIVE và ghi Outbox event. */
    private final NewsletterCampaignDispatcher campaignDispatcher;

    /**
     * Tạo campaign SENDING, xếp hàng gửi từng lô 50 subscriber ACTIVE và đánh dấu SENT.
     */
    @Transactional
    public CampaignResult execute(UUID postId, String subject, String postSlug, String excerpt) {
        NewsletterCampaign campaign = campaignRepository.save(
                NewsletterCampaign.createSending(postId, subject, Instant.now())
        );
        return campaignDispatcher.dispatchAndComplete(campaign, postSlug, excerpt);
    }
}
