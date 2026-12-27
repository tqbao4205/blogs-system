package com.blogs.engagement.newsletter.application.usecase;

import com.blogs.engagement.newsletter.application.query.SubscriberResult;
import com.blogs.engagement.newsletter.domain.model.NewsletterSubscriber;
import com.blogs.engagement.newsletter.domain.model.SubscriberStatus;
import com.blogs.engagement.newsletter.domain.repository.NewsletterSubscriberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

/**
 * UC-27: Xác nhận đăng ký nhận Newsletter bằng token trong email (Double Opt-in).
 */
@Service
@RequiredArgsConstructor
public class ConfirmSubscriptionUseCase {

    /** Repository lưu trữ subscriber. */
    private final NewsletterSubscriberRepository subscriberRepository;

    /**
     * Kiểm tra confirmToken hợp lệ và chuyển trạng thái subscriber sang ACTIVE.
     * Nếu subscriber đã ACTIVE từ trước thì trả về luôn (idempotent).
     */
    @Transactional
    public SubscriberResult execute(String token) {
        String trimmed = token == null ? "" : token.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("Confirmation token must not be blank");
        }

        NewsletterSubscriber subscriber = subscriberRepository.findByConfirmToken(trimmed)
                .orElseThrow(() -> new IllegalArgumentException("Invalid or expired confirmation token"));

        if (subscriber.getStatus() == SubscriberStatus.ACTIVE) {
            return SubscriberResult.from(subscriber);
        }

        NewsletterSubscriber confirmed = subscriberRepository.save(subscriber.confirm(Instant.now()));
        return SubscriberResult.from(confirmed);
    }
}
