package com.blogs.engagement.newsletter.application.usecase;

import com.blogs.engagement.newsletter.application.port.NewsletterEventPublisher;
import com.blogs.engagement.newsletter.application.query.CampaignResult;
import com.blogs.engagement.newsletter.domain.model.NewsletterCampaign;
import com.blogs.engagement.newsletter.domain.model.NewsletterSubscriber;
import com.blogs.engagement.newsletter.domain.repository.NewsletterCampaignRepository;
import com.blogs.engagement.newsletter.domain.repository.NewsletterSubscriberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;

/**
 * Helper dùng chung cho UC-72 và UC-68: quét từng lô 50 subscriber ACTIVE,
 * đẩy event NEWSLETTER_DELIVERY_REQUESTED vào Outbox và đánh dấu campaign SENT.
 */
@Component
@RequiredArgsConstructor
public class NewsletterCampaignDispatcher {

    static final int BATCH_SIZE = 50;

    private final NewsletterCampaignRepository campaignRepository;
    private final NewsletterSubscriberRepository subscriberRepository;
    private final NewsletterEventPublisher newsletterEventPublisher;

    /**
     * Thực thi gửi theo từng lô 50 subscriber ACTIVE và cập nhật trạng thái SENT cho campaign.
     */
    public CampaignResult dispatchAndComplete(NewsletterCampaign sendingCampaign, String postSlug, String excerpt) {
        int sent = 0;
        int page = 0;
        while (true) {
            List<NewsletterSubscriber> batch = subscriberRepository.findActiveBatch(page, BATCH_SIZE);
            if (batch.isEmpty()) {
                break;
            }
            for (NewsletterSubscriber subscriber : batch) {
                newsletterEventPublisher.publishDeliveryRequested(sendingCampaign, subscriber, postSlug, excerpt);
                sent++;
            }
            if (batch.size() < BATCH_SIZE) {
                break;
            }
            page++;
        }

        NewsletterCampaign completed = campaignRepository.save(sendingCampaign.markSent(sent, 0, Instant.now()));
        return CampaignResult.from(completed);
    }
}
