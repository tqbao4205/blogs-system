package com.blogs.engagement.newsletter.application.usecase;

import com.blogs.engagement.newsletter.application.port.NewsletterEventPublisher;
import com.blogs.engagement.newsletter.application.query.CampaignResult;
import com.blogs.engagement.newsletter.domain.model.NewsletterCampaign;
import com.blogs.engagement.newsletter.domain.model.NewsletterSubscriber;
import com.blogs.engagement.newsletter.domain.repository.NewsletterCampaignRepository;
import com.blogs.engagement.newsletter.domain.repository.NewsletterSubscriberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * UC-72: Tạo và gửi chiến dịch Newsletter theo từng lô (batch 50 email) cho toàn bộ subscriber ACTIVE.
 * Có thể được kích hoạt thủ công bởi Admin hoặc tự động khi blog-service publish bài mới.
 */
@Service
@RequiredArgsConstructor
public class SendNewsletterCampaignUseCase {

    static final int BATCH_SIZE = 50;

    /** Repository lưu trữ campaign. */
    private final NewsletterCampaignRepository campaignRepository;
    /** Repository đọc danh sách subscriber ACTIVE theo lô. */
    private final NewsletterSubscriberRepository subscriberRepository;
    /** Port ghi event gửi email vào Outbox -> Kafka. */
    private final NewsletterEventPublisher newsletterEventPublisher;

    /**
     * Tạo campaign SENDING, quét từng lô 50 subscriber ACTIVE để ghi event NEWSLETTER_DELIVERY_REQUESTED
     * vào Outbox, sau đó đánh dấu SENT kèm tổng số email đã xếp hàng gửi.
     */
    @Transactional
    public CampaignResult execute(UUID postId, String subject, String postSlug, String excerpt) {
        Instant now = Instant.now();
        NewsletterCampaign campaign = campaignRepository.save(
                NewsletterCampaign.createSending(postId, subject, now)
        );

        int sent = 0;
        int page = 0;
        while (true) {
            List<NewsletterSubscriber> batch = subscriberRepository.findActiveBatch(page, BATCH_SIZE);
            if (batch.isEmpty()) {
                break;
            }
            for (NewsletterSubscriber subscriber : batch) {
                newsletterEventPublisher.publishDeliveryRequested(campaign, subscriber, postSlug, excerpt);
                sent++;
            }
            if (batch.size() < BATCH_SIZE) {
                break;
            }
            page++;
        }

        NewsletterCampaign completed = campaignRepository.save(campaign.markSent(sent, 0, Instant.now()));
        return CampaignResult.from(completed);
    }
}
