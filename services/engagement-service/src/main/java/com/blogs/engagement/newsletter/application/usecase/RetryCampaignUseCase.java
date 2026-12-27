package com.blogs.engagement.newsletter.application.usecase;

import com.blogs.engagement.newsletter.application.query.CampaignResult;
import com.blogs.engagement.newsletter.domain.model.NewsletterCampaign;
import com.blogs.engagement.newsletter.domain.repository.NewsletterCampaignRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * UC-68: Admin gửi lại một chiến dịch Newsletter đang ở trạng thái FAILED.
 */
@Service
@RequiredArgsConstructor
public class RetryCampaignUseCase {

    /** Repository đọc và cập nhật campaign. */
    private final NewsletterCampaignRepository campaignRepository;
    /** Helper chia lô 50 subscriber ACTIVE và ghi Outbox event. */
    private final NewsletterCampaignDispatcher campaignDispatcher;

    /**
     * Kiểm tra campaign tồn tại và đang FAILED, chuyển sang SENDING rồi gửi lại theo lô 50.
     */
    @Transactional
    public CampaignResult execute(UUID campaignId) {
        NewsletterCampaign existing = campaignRepository.findById(campaignId)
                .orElseThrow(() -> new IllegalArgumentException("Campaign not found: " + campaignId));
        NewsletterCampaign retrying = campaignRepository.save(existing.prepareForRetry());
        return campaignDispatcher.dispatchAndComplete(retrying, null, "");
    }
}
