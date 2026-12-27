package com.blogs.engagement.newsletter.application.usecase;

import com.blogs.engagement.newsletter.application.query.SubscriberResult;
import com.blogs.engagement.newsletter.domain.model.NewsletterSubscriber;
import com.blogs.engagement.newsletter.domain.model.SubscriberStatus;
import com.blogs.engagement.newsletter.domain.repository.NewsletterSubscriberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * UC-29: Hủy đăng ký nhận Newsletter 1-click qua token ở cuối email.
 */
@Service
@RequiredArgsConstructor
public class UnsubscribeNewsletterUseCase {

    /** Repository lưu trữ subscriber. */
    private final NewsletterSubscriberRepository subscriberRepository;

    /**
     * Tìm subscriber theo unsubToken và chuyển trạng thái sang UNSUBSCRIBED (idempotent).
     */
    @Transactional
    public SubscriberResult execute(String token) {
        String trimmed = token == null ? "" : token.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("Unsubscribe token must not be blank");
        }

        NewsletterSubscriber subscriber = subscriberRepository.findByUnsubToken(trimmed)
                .orElseThrow(() -> new IllegalArgumentException("Invalid unsubscribe token"));

        if (subscriber.getStatus() == SubscriberStatus.UNSUBSCRIBED) {
            return SubscriberResult.from(subscriber);
        }

        NewsletterSubscriber unsubscribed = subscriberRepository.save(subscriber.unsubscribe());
        return SubscriberResult.from(unsubscribed);
    }
}
