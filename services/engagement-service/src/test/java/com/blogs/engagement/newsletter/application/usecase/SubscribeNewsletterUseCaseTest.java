package com.blogs.engagement.newsletter.application.usecase;

import com.blogs.engagement.newsletter.application.port.NewsletterEventPublisher;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SubscribeNewsletterUseCaseTest {

    @Mock
    private NewsletterSubscriberRepository subscriberRepository;
    @Mock
    private NewsletterEventPublisher eventPublisher;

    @Test
    void subscribesNewEmailAsPendingAndPublishesConfirmEvent() {
        SubscribeNewsletterUseCase useCase = new SubscribeNewsletterUseCase(subscriberRepository, eventPublisher);
        UUID userId = UUID.randomUUID();

        when(subscriberRepository.findByEmail("reader@example.com")).thenReturn(Optional.empty());
        when(subscriberRepository.save(any(NewsletterSubscriber.class))).thenAnswer(inv -> inv.getArgument(0));

        SubscriberResult result = useCase.execute("  Reader@Example.com ", userId);

        assertThat(result.email()).isEqualTo("reader@example.com");
        assertThat(result.status()).isEqualTo(SubscriberStatus.PENDING);
        verify(subscriberRepository).save(any(NewsletterSubscriber.class));
        verify(eventPublisher).publishConfirmRequested(any(NewsletterSubscriber.class));
    }

    @Test
    void returnsActiveSubscriberIdempotentlyWithoutResendingEmail() {
        SubscribeNewsletterUseCase useCase = new SubscribeNewsletterUseCase(subscriberRepository, eventPublisher);
        Instant now = Instant.now();
        NewsletterSubscriber active = NewsletterSubscriber.reconstitute(
                UUID.randomUUID(), "active@example.com", null, SubscriberStatus.ACTIVE,
                "c-tok", "u-tok", now, now);

        when(subscriberRepository.findByEmail("active@example.com")).thenReturn(Optional.of(active));

        SubscriberResult result = useCase.execute("active@example.com", null);

        assertThat(result.status()).isEqualTo(SubscriberStatus.ACTIVE);
        verify(subscriberRepository, never()).save(any());
        verifyNoInteractions(eventPublisher);
    }

    @Test
    void refreshesPendingOrUnsubscribedSubscriberAndPublishesConfirmEvent() {
        SubscribeNewsletterUseCase useCase = new SubscribeNewsletterUseCase(subscriberRepository, eventPublisher);
        Instant now = Instant.now();
        NewsletterSubscriber unsub = NewsletterSubscriber.reconstitute(
                UUID.randomUUID(), "back@example.com", null, SubscriberStatus.UNSUBSCRIBED,
                "old-c", "u-tok", now, now);

        when(subscriberRepository.findByEmail("back@example.com")).thenReturn(Optional.of(unsub));
        when(subscriberRepository.save(any(NewsletterSubscriber.class))).thenAnswer(inv -> inv.getArgument(0));

        SubscriberResult result = useCase.execute("back@example.com", null);

        assertThat(result.status()).isEqualTo(SubscriberStatus.PENDING);
        verify(subscriberRepository).save(any(NewsletterSubscriber.class));
        verify(eventPublisher).publishConfirmRequested(any(NewsletterSubscriber.class));
    }
}
