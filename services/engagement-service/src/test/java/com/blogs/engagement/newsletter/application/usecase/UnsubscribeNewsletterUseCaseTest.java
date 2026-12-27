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
class UnsubscribeNewsletterUseCaseTest {

    @Mock
    private NewsletterSubscriberRepository subscriberRepository;

    @Test
    void unsubscribesActiveSubscriberByToken() {
        UnsubscribeNewsletterUseCase useCase = new UnsubscribeNewsletterUseCase(subscriberRepository);
        Instant now = Instant.now();
        NewsletterSubscriber active = NewsletterSubscriber.reconstitute(
                UUID.randomUUID(), "u@example.com", null, SubscriberStatus.ACTIVE,
                "c-tok", "u-tok", now, now);

        when(subscriberRepository.findByUnsubToken("u-tok")).thenReturn(Optional.of(active));
        when(subscriberRepository.save(any(NewsletterSubscriber.class))).thenAnswer(inv -> inv.getArgument(0));

        SubscriberResult result = useCase.execute("u-tok");

        assertThat(result.status()).isEqualTo(SubscriberStatus.UNSUBSCRIBED);
        verify(subscriberRepository).save(any(NewsletterSubscriber.class));
    }

    @Test
    void returnsAlreadyUnsubscribedIdempotentlyWithoutSaving() {
        UnsubscribeNewsletterUseCase useCase = new UnsubscribeNewsletterUseCase(subscriberRepository);
        Instant now = Instant.now();
        NewsletterSubscriber unsub = NewsletterSubscriber.reconstitute(
                UUID.randomUUID(), "u@example.com", null, SubscriberStatus.UNSUBSCRIBED,
                "c-tok", "u-tok", now, now);

        when(subscriberRepository.findByUnsubToken("u-tok")).thenReturn(Optional.of(unsub));

        SubscriberResult result = useCase.execute("u-tok");

        assertThat(result.status()).isEqualTo(SubscriberStatus.UNSUBSCRIBED);
        verify(subscriberRepository, never()).save(any());
    }

    @Test
    void rejectsBlankOrUnknownUnsubscribeToken() {
        UnsubscribeNewsletterUseCase useCase = new UnsubscribeNewsletterUseCase(subscriberRepository);

        assertThatThrownBy(() -> useCase.execute("   ")).isInstanceOf(IllegalArgumentException.class);
        when(subscriberRepository.findByUnsubToken("bad")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> useCase.execute("bad")).isInstanceOf(IllegalArgumentException.class);
    }
}
