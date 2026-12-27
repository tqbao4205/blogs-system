package com.blogs.engagement.newsletter.domain.model;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class NewsletterDomainTest {

    @Test
    void createNormalizesEmailAndGeneratesTokens() {
        UUID userId = UUID.randomUUID();
        Instant now = Instant.parse("2026-12-27T01:00:00Z");

        NewsletterSubscriber subscriber = NewsletterSubscriber.create("  Alice@Example.COM ", userId, now);

        assertThat(subscriber.getId()).isNotNull();
        assertThat(subscriber.getEmail()).isEqualTo("alice@example.com");
        assertThat(subscriber.getUserId()).isEqualTo(userId);
        assertThat(subscriber.getStatus()).isEqualTo(SubscriberStatus.PENDING);
        assertThat(subscriber.getConfirmToken()).hasSize(32);
        assertThat(subscriber.getUnsubToken()).hasSize(32);
        assertThat(subscriber.getCreatedAt()).isEqualTo(now);
        assertThat(subscriber.getConfirmedAt()).isNull();
    }

    @Test
    void refreshForConfirmationRotatesTokenAndResetsToPending() {
        Instant now = Instant.now();
        NewsletterSubscriber existing = NewsletterSubscriber.create("bob@example.com", null, now);
        UUID newUserId = UUID.randomUUID();

        NewsletterSubscriber refreshed = existing.refreshForConfirmation(newUserId);

        assertThat(refreshed.getId()).isEqualTo(existing.getId());
        assertThat(refreshed.getUserId()).isEqualTo(newUserId);
        assertThat(refreshed.getStatus()).isEqualTo(SubscriberStatus.PENDING);
        assertThat(refreshed.getConfirmToken()).isNotEqualTo(existing.getConfirmToken());
        assertThat(refreshed.getUnsubToken()).isEqualTo(existing.getUnsubToken());
    }

    @Test
    void confirmTransitionsPendingToActiveAndIsIdempotent() {
        Instant t1 = Instant.parse("2026-12-27T01:00:00Z");
        Instant t2 = Instant.parse("2026-12-27T02:00:00Z");
        NewsletterSubscriber pending = NewsletterSubscriber.create("c@example.com", null, t1);

        NewsletterSubscriber confirmed = pending.confirm(t2);
        assertThat(confirmed.getStatus()).isEqualTo(SubscriberStatus.ACTIVE);
        assertThat(confirmed.getConfirmedAt()).isEqualTo(t2);

        // Idempotent: confirm lần 2 giữ nguyên instance và confirmedAt cũ
        assertThat(confirmed.confirm(Instant.now())).isSameAs(confirmed);

        // Unsubscribe & idempotent
        NewsletterSubscriber unsub = confirmed.unsubscribe();
        assertThat(unsub.getStatus()).isEqualTo(SubscriberStatus.UNSUBSCRIBED);
        assertThat(unsub.unsubscribe()).isSameAs(unsub);
    }

    @Test
    void createRejectsBlankOrInvalidEmail() {
        Instant now = Instant.now();
        assertThatThrownBy(() -> NewsletterSubscriber.create("   ", null, now))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> NewsletterSubscriber.create("invalid-email", null, now))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void campaignLifecycleTransitionsAndValidation() {
        UUID postId = UUID.randomUUID();
        Instant t1 = Instant.parse("2026-12-27T01:00:00Z");
        Instant t2 = Instant.parse("2026-12-27T01:05:00Z");

        NewsletterCampaign sending = NewsletterCampaign.createSending(postId, "  New Post  ", t1);
        assertThat(sending.getId()).isNotNull();
        assertThat(sending.getPostId()).isEqualTo(postId);
        assertThat(sending.getSubject()).isEqualTo("New Post");
        assertThat(sending.getStatus()).isEqualTo(CampaignStatus.SENDING);
        assertThat(sending.getSentCount()).isZero();
        assertThat(sending.getFailedCount()).isZero();
        assertThat(sending.getCreatedAt()).isEqualTo(t1);
        assertThat(sending.getSentAt()).isNull();

        NewsletterCampaign sent = sending.markSent(12, 1, t2);
        assertThat(sent.getStatus()).isEqualTo(CampaignStatus.SENT);
        assertThat(sent.getSentCount()).isEqualTo(12);
        assertThat(sent.getFailedCount()).isEqualTo(1);
        assertThat(sent.getSentAt()).isEqualTo(t2);

        NewsletterCampaign failed = sending.markFailed(3, 4);
        assertThat(failed.getStatus()).isEqualTo(CampaignStatus.FAILED);
        assertThat(failed.getSentCount()).isEqualTo(3);
        assertThat(failed.getFailedCount()).isEqualTo(4);

        NewsletterCampaign retried = failed.prepareForRetry();
        assertThat(retried.getStatus()).isEqualTo(CampaignStatus.SENDING);
        assertThat(retried.getSentCount()).isZero();
        assertThat(retried.getFailedCount()).isZero();

        assertThatThrownBy(sent::prepareForRetry)
                .isInstanceOf(IllegalArgumentException.class);

        assertThatThrownBy(() -> NewsletterCampaign.createSending(postId, "   ", t1))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
