package com.blogs.engagement.newsletter.application.port;

import com.blogs.engagement.newsletter.domain.model.NewsletterCampaign;
import com.blogs.engagement.newsletter.domain.model.NewsletterSubscriber;

/**
 * Port ở tầng Application dùng để phát sự kiện newsletter qua Outbox -> Kafka.
 */
public interface NewsletterEventPublisher {

    /**
     * Ghi event NEWSLETTER_CONFIRM_REQUESTED vào Outbox để notification-service gửi email xác nhận.
     */
    void publishConfirmRequested(NewsletterSubscriber subscriber);

    /**
     * Ghi event NEWSLETTER_DELIVERY_REQUESTED vào Outbox cho từng subscriber ACTIVE (UC-72).
     */
    void publishDeliveryRequested(NewsletterCampaign campaign, NewsletterSubscriber subscriber, String postSlug, String excerpt);
}
