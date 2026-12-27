package com.blogs.engagement.newsletter.application.usecase;

import com.blogs.engagement.newsletter.application.port.NewsletterEventPublisher;
import com.blogs.engagement.newsletter.application.query.SubscriberResult;
import com.blogs.engagement.newsletter.domain.model.NewsletterSubscriber;
import com.blogs.engagement.newsletter.domain.model.SubscriberStatus;
import com.blogs.engagement.newsletter.domain.repository.NewsletterSubscriberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

/**
 * UC-26: Đăng ký nhận Newsletter theo quy trình Double Opt-in.
 * - Nếu email đã ACTIVE: trả về kết quả idempotent, không gửi lại email xác nhận.
 * - Nếu email chưa tồn tại hoặc đang PENDING / UNSUBSCRIBED: lưu trạng thái PENDING + token mới
 *   và ghi event NEWSLETTER_CONFIRM_REQUESTED vào Outbox để gửi email xác nhận.
 */
@Service
@RequiredArgsConstructor
public class SubscribeNewsletterUseCase {

    /** Repository lưu trữ subscriber. */
    private final NewsletterSubscriberRepository subscriberRepository;
    /** Port ghi event vào Outbox -> Kafka. */
    private final NewsletterEventPublisher newsletterEventPublisher;

    /**
     * Thực thi đăng ký nhận bản tin cho email đầu vào.
     */
    @Transactional
    public SubscriberResult execute(String rawEmail, UUID userId) {
        String normalizedEmail = rawEmail == null ? "" : rawEmail.trim().toLowerCase();
        Optional<NewsletterSubscriber> existingOpt = subscriberRepository.findByEmail(normalizedEmail);

        if (existingOpt.isPresent() && existingOpt.get().getStatus() == SubscriberStatus.ACTIVE) {
            return SubscriberResult.from(existingOpt.get());
        }

        NewsletterSubscriber toSave = existingOpt
                .map(existing -> existing.refreshForConfirmation(userId))
                .orElseGet(() -> NewsletterSubscriber.create(normalizedEmail, userId, Instant.now()));

        NewsletterSubscriber saved = subscriberRepository.save(toSave);
        newsletterEventPublisher.publishConfirmRequested(saved);
        return SubscriberResult.from(saved);
    }
}
