package com.blogs.notification.consumer;

import com.blogs.notification.service.EmailService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NewsletterEventConsumerTest {

    @Mock
    private StringRedisTemplate redisTemplate;
    @Mock
    private ValueOperations<String, String> valueOperations;
    @Mock
    private EmailService emailService;

    private NewsletterEventConsumer consumer;

    @BeforeEach
    void setUp() {
        consumer = new NewsletterEventConsumer(new ObjectMapper(), redisTemplate, emailService);
    }

    @Test
    void onNewsletterEvent_confirmRequested_sendsConfirmEmail() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.setIfAbsent("blogs:notif:processed:evt-1", "1", Duration.ofHours(24)))
                .thenReturn(true);

        String payload = """
                {
                  "eventId": "evt-1",
                  "eventType": "NEWSLETTER_CONFIRM_REQUESTED",
                  "email": "alice@example.com",
                  "confirmToken": "confirm-123"
                }
                """;

        consumer.onNewsletterEvent(payload);

        verify(emailService).sendNewsletterConfirmEmail("alice@example.com", "confirm-123");
    }

    @Test
    void onNewsletterEvent_deliveryRequested_sendsDeliveryEmail() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.setIfAbsent("blogs:notif:processed:evt-2", "1", Duration.ofHours(24)))
                .thenReturn(true);

        String payload = """
                {
                  "eventId": "evt-2",
                  "eventType": "NEWSLETTER_DELIVERY_REQUESTED",
                  "email": "bob@example.com",
                  "subject": "Weekly Digest",
                  "postSlug": "weekly-digest",
                  "excerpt": "Summary",
                  "unsubToken": "unsub-456"
                }
                """;

        consumer.onNewsletterEvent(payload);

        verify(emailService).sendNewsletterDeliveryEmail(
                "bob@example.com", "Weekly Digest", "weekly-digest", "Summary", "unsub-456");
    }

    @Test
    void onNewsletterEvent_duplicateEvent_skipsEmail() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.setIfAbsent("blogs:notif:processed:evt-dup", "1", Duration.ofHours(24)))
                .thenReturn(false);

        String payload = """
                {
                  "eventId": "evt-dup",
                  "eventType": "NEWSLETTER_CONFIRM_REQUESTED",
                  "email": "alice@example.com",
                  "confirmToken": "confirm-123"
                }
                """;

        consumer.onNewsletterEvent(payload);

        verify(emailService, never()).sendNewsletterConfirmEmail(anyString(), anyString());
    }

    @Test
    void onNewsletterEvent_sendFails_deletesIdempotencyKeyAndRethrows() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.setIfAbsent("blogs:notif:processed:evt-err", "1", Duration.ofHours(24)))
                .thenReturn(true);
        doThrow(new RuntimeException("SMTP down"))
                .when(emailService).sendNewsletterConfirmEmail(anyString(), anyString());

        String payload = """
                {
                  "eventId": "evt-err",
                  "eventType": "NEWSLETTER_CONFIRM_REQUESTED",
                  "email": "alice@example.com",
                  "confirmToken": "confirm-123"
                }
                """;

        assertThatThrownBy(() -> consumer.onNewsletterEvent(payload))
                .isInstanceOf(IllegalStateException.class);
        verify(redisTemplate).delete("blogs:notif:processed:evt-err");
    }
}
