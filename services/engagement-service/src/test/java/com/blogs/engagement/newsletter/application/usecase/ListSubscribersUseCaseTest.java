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
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ListSubscribersUseCaseTest {

    @Mock
    private NewsletterSubscriberRepository subscriberRepository;

    @Test
    void listsAllOrFilteredSubscribers() {
        ListSubscribersUseCase useCase = new ListSubscribersUseCase(subscriberRepository);
        NewsletterSubscriber s1 = NewsletterSubscriber.create("a@b.com", null, Instant.now());
        NewsletterSubscriber s2 = NewsletterSubscriber.create("b@b.com", null, Instant.now()).confirm(Instant.now());

        when(subscriberRepository.findAllForAdmin(null)).thenReturn(List.of(s1, s2));
        when(subscriberRepository.findAllForAdmin(SubscriberStatus.ACTIVE)).thenReturn(List.of(s2));

        List<SubscriberResult> all = useCase.execute(null);
        assertThat(all).hasSize(2);

        List<SubscriberResult> active = useCase.execute(SubscriberStatus.ACTIVE);
        assertThat(active).hasSize(1);
        assertThat(active.get(0).email()).isEqualTo("b@b.com");
    }
}
