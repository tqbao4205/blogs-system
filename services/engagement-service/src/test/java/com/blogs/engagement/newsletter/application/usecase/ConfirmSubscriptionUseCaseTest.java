package com.blogs.engagement.newsletter.application.usecase;

import com.blogs.engagement.newsletter.application.query.SubscriberResult;
import com.blogs.engagement.newsletter.domain.model.NewsletterSubscriber;
import com.blogs.engagement.newsletter.domain.model.SubscriberStatus;
import com.blogs.engagement.newsletter.domain.repository.NewsletterSubscriberRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ConfirmSubscriptionUseCaseTest {

    @Mock
    private NewsletterSubscriberRepository subscriberRepository;

    @Test
    void confirmsPendingSubscriberByToken() {
        ConfirmSubscriptionUseCase useCase = new ConfirmSubscriptionUseCase(subscriberRepository);
        NewsletterSubscriber pending = NewsletterSubscriber.create("u@example.com", null, Instant.now());

        when(subscriberRepository.findByConfirmToken(pending.getConfirmToken())).thenReturn(Optional.of(pending));
        when(subscriberRepository.save(any(NewsletterSubscriber.class))).thenAnswer(inv -> inv.getArgument(0));

        SubscriberResult result = useCase.execute(pending.getConfirmToken());

        assertThat(result.status()).isEqualTo(SubscriberStatus.ACTIVE);
        assertThat(result.confirmedAt()).isNotNull();
        verify(subscriberRepository).save(any(NewsletterSubscriber.class));
    }

    @Test
    void returnsActiveSubscriberIdempotentlyWithoutSaving() {
        ConfirmSubscriptionUseCase useCase = new ConfirmSubscriptionUseCase(subscriberRepository);
        Instant now = Instant.now();
        NewsletterSubscriber active = NewsletterSubscriber.reconstitute(
                UUID.randomUUID(), "u@example.com", null, SubscriberStatus.ACTIVE,
                "tok-1", "u-tok", now, now);

        when(subscriberRepository.findByConfirmToken("tok-1")).thenReturn(Optional.of(active));

        SubscriberResult result = useCase.execute("tok-1");

        assertThat(result.status()).isEqualTo(SubscriberStatus.ACTIVE);
        verify(subscriberRepository, never()).save(any());
    }

    @Test
    void rejectsBlankOrUnknownToken() {
        ConfirmSubscriptionUseCase useCase = new ConfirmSubscriptionUseCase(subscriberRepository);

        assertThatThrownBy(() -> useCase.execute("   ")).isInstanceOf(IllegalArgumentException.class);
        when(subscriberRepository.findByConfirmToken("missing")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> useCase.execute("missing")).isInstanceOf(IllegalArgumentException.class);
    }
}
