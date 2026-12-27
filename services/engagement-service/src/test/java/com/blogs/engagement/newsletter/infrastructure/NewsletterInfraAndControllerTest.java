package com.blogs.engagement.newsletter.infrastructure;

import com.blogs.common.outbox.OutboxService;
import com.blogs.common.web.ApiResponse;
import com.blogs.engagement.newsletter.application.query.SubscriberResult;
import com.blogs.engagement.newsletter.application.usecase.ConfirmSubscriptionUseCase;
import com.blogs.engagement.newsletter.application.usecase.ListSubscribersUseCase;
import com.blogs.engagement.newsletter.application.usecase.SubscribeNewsletterUseCase;
import com.blogs.engagement.newsletter.application.usecase.UnsubscribeNewsletterUseCase;
import com.blogs.engagement.newsletter.domain.model.NewsletterSubscriber;
import com.blogs.engagement.newsletter.domain.model.SubscriberStatus;
import com.blogs.engagement.newsletter.infrastructure.messaging.OutboxNewsletterEventPublisher;
import com.blogs.engagement.newsletter.infrastructure.persistence.adapter.NewsletterSubscriberRepositoryAdapter;
import com.blogs.engagement.newsletter.infrastructure.persistence.entity.NewsletterSubscriberJpaEntity;
import com.blogs.engagement.newsletter.infrastructure.persistence.mapper.NewsletterPersistenceMapper;
import com.blogs.engagement.newsletter.infrastructure.persistence.repository.SpringDataNewsletterSubscriberRepository;
import com.blogs.engagement.newsletter.interfaces.rest.AdminNewsletterController;
import com.blogs.engagement.newsletter.interfaces.rest.NewsletterController;
import com.blogs.engagement.newsletter.interfaces.rest.dto.SubscribeNewsletterRequest;
import com.blogs.engagement.newsletter.interfaces.rest.dto.SubscriberResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.jwt.Jwt;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NewsletterInfraAndControllerTest {

    @Mock private SpringDataNewsletterSubscriberRepository springDataRepo;
    @Mock private OutboxService outboxService;
    @Mock private SubscribeNewsletterUseCase subscribeNewsletterUseCase;
    @Mock private ConfirmSubscriptionUseCase confirmSubscriptionUseCase;
    @Mock private UnsubscribeNewsletterUseCase unsubscribeNewsletterUseCase;
    @Mock private ListSubscribersUseCase listSubscribersUseCase;

    @Test
    void subscriberRepositoryAdapter_mapsFindAndSave() {
        NewsletterSubscriberRepositoryAdapter adapter =
                new NewsletterSubscriberRepositoryAdapter(springDataRepo, new NewsletterPersistenceMapper());
        Instant now = Instant.now();
        NewsletterSubscriber sub = NewsletterSubscriber.create("a@b.com", null, now);
        NewsletterSubscriberJpaEntity entity = new NewsletterSubscriberJpaEntity(
                sub.getId(), sub.getEmail(), null, SubscriberStatus.PENDING,
                sub.getConfirmToken(), sub.getUnsubToken(), now, null);

        when(springDataRepo.findByEmail("a@b.com")).thenReturn(Optional.of(entity));
        when(springDataRepo.findByConfirmToken(sub.getConfirmToken())).thenReturn(Optional.of(entity));
        when(springDataRepo.findByUnsubToken(sub.getUnsubToken())).thenReturn(Optional.of(entity));
        when(springDataRepo.findAllByOrderByCreatedAtDesc()).thenReturn(java.util.List.of(entity));
        when(springDataRepo.findByStatusOrderByCreatedAtDesc(SubscriberStatus.PENDING)).thenReturn(java.util.List.of(entity));
        when(springDataRepo.save(any(NewsletterSubscriberJpaEntity.class))).thenReturn(entity);

        assertThat(adapter.findByEmail("a@b.com")).isPresent();
        assertThat(adapter.findByConfirmToken(sub.getConfirmToken())).isPresent();
        assertThat(adapter.findByUnsubToken(sub.getUnsubToken())).isPresent();
        assertThat(adapter.findAllForAdmin(null)).hasSize(1);
        assertThat(adapter.findAllForAdmin(SubscriberStatus.PENDING)).hasSize(1);
        NewsletterSubscriber saved = adapter.save(sub);
        assertThat(saved.getEmail()).isEqualTo("a@b.com");
    }

    @Test
    void outboxNewsletterEventPublisher_savesConfirmRequestedEvent() {
        OutboxNewsletterEventPublisher publisher = new OutboxNewsletterEventPublisher(outboxService);
        NewsletterSubscriber sub = NewsletterSubscriber.create("a@b.com", null, Instant.now());

        publisher.publishConfirmRequested(sub);

        verify(outboxService).saveEvent(
                any(UUID.class),
                eq("NEWSLETTER_SUBSCRIBER"),
                eq(sub.getId()),
                eq("NEWSLETTER_CONFIRM_REQUESTED"),
                any(),
                any(Instant.class)
        );
    }

    @Test
    void newsletterController_subscribesConfirmsAndUnsubscribes() {
        NewsletterController controller = new NewsletterController(
                subscribeNewsletterUseCase,
                confirmSubscriptionUseCase,
                unsubscribeNewsletterUseCase
        );
        Instant now = Instant.now();
        UUID userId = UUID.randomUUID();
        SubscriberResult res = new SubscriberResult(UUID.randomUUID(), "a@b.com", SubscriberStatus.PENDING, now, null);
        SubscriberResult activeRes = new SubscriberResult(res.id(), "a@b.com", SubscriberStatus.ACTIVE, now, now);
        SubscriberResult unsubRes = new SubscriberResult(res.id(), "a@b.com", SubscriberStatus.UNSUBSCRIBED, now, now);

        when(subscribeNewsletterUseCase.execute("a@b.com", null)).thenReturn(res);
        when(subscribeNewsletterUseCase.execute("a@b.com", userId)).thenReturn(res);
        when(confirmSubscriptionUseCase.execute("tok-1")).thenReturn(activeRes);
        when(unsubscribeNewsletterUseCase.execute("u-1")).thenReturn(unsubRes);

        ResponseEntity<ApiResponse<SubscriberResponse>> anonResp =
                controller.subscribe(new SubscribeNewsletterRequest("a@b.com"), null);
        assertThat(anonResp.getStatusCode()).isEqualTo(HttpStatus.ACCEPTED);
        assertThat(anonResp.getBody().data().email()).isEqualTo("a@b.com");

        Jwt jwt = Jwt.withTokenValue("tok").header("alg", "none").subject(userId.toString()).build();
        ResponseEntity<ApiResponse<SubscriberResponse>> authResp =
                controller.subscribe(new SubscribeNewsletterRequest("a@b.com"), jwt);
        assertThat(authResp.getStatusCode()).isEqualTo(HttpStatus.ACCEPTED);

        ResponseEntity<ApiResponse<SubscriberResponse>> confirmedResp = controller.confirm("tok-1");
        assertThat(confirmedResp.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(confirmedResp.getBody().data().status()).isEqualTo(SubscriberStatus.ACTIVE);

        ResponseEntity<ApiResponse<SubscriberResponse>> unsubResp = controller.unsubscribe("u-1");
        assertThat(unsubResp.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(unsubResp.getBody().data().status()).isEqualTo(SubscriberStatus.UNSUBSCRIBED);
    }

    @Test
    void adminNewsletterController_listsSubscribers() {
        AdminNewsletterController adminController = new AdminNewsletterController(listSubscribersUseCase);
        Instant now = Instant.now();
        SubscriberResult item = new SubscriberResult(UUID.randomUUID(), "a@b.com", SubscriberStatus.ACTIVE, now, now);
        when(listSubscribersUseCase.execute(SubscriberStatus.ACTIVE)).thenReturn(java.util.List.of(item));

        ResponseEntity<ApiResponse<java.util.List<SubscriberResponse>>> resp =
                adminController.listSubscribers(SubscriberStatus.ACTIVE);
        assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(resp.getBody().data()).hasSize(1);
    }
}
