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
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class IdentityEventConsumerTest {

    @Mock private StringRedisTemplate redisTemplate;
    @Mock private ValueOperations<String, String> valueOperations;
    @Mock private EmailService emailService;

    private IdentityEventConsumer consumer;

    @BeforeEach
    void setUp() {
        consumer = new IdentityEventConsumer(new ObjectMapper(), redisTemplate, emailService);
    }

    @Test
    void skipsWelcomeEmailAndDuplicateUserRegisteredEvent() {
        String payload = "{\"eventId\":\"e1\",\"eventType\":\"USER_REGISTERED\",\"email\":\"a@b.com\",\"displayName\":\"Alice\"}";
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.setIfAbsent("blogs:notif:processed:e1", "1", Duration.ofHours(24)))
                .thenReturn(true, false);

        consumer.onIdentityEvent(payload);
        consumer.onIdentityEvent(payload);

        verify(emailService, never()).sendWelcomeEmail(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any());
    }

    @Test
    void routesVerificationAndPasswordResetEvents() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.setIfAbsent("blogs:notif:processed:e2", "1", Duration.ofHours(24))).thenReturn(true);
        when(valueOperations.setIfAbsent("blogs:notif:processed:e3", "1", Duration.ofHours(24))).thenReturn(true);

        consumer.onIdentityEvent("{\"eventId\":\"e2\",\"eventType\":\"VERIFICATION_EMAIL_REQUESTED\",\"email\":\"a@b.com\",\"displayName\":\"Alice\",\"verificationToken\":\"t1\"}");
        consumer.onIdentityEvent("{\"eventId\":\"e3\",\"eventType\":\"PASSWORD_RESET_REQUESTED\",\"email\":\"a@b.com\",\"displayName\":\"Admin\",\"resetToken\":\"r1\",\"admin\":true}");

        verify(emailService).sendVerificationEmail("a@b.com", "Alice", "t1");
        verify(emailService).sendPasswordResetEmail("a@b.com", "Admin", "r1", true);
    }

    @Test
    void deletesIdempotencyKeyWhenEmailSendingFails() {
        String payload = "{\"eventId\":\"e4\",\"eventType\":\"VERIFICATION_EMAIL_REQUESTED\",\"email\":\"a@b.com\",\"displayName\":\"Alice\",\"verificationToken\":\"t1\"}";
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.setIfAbsent("blogs:notif:processed:e4", "1", Duration.ofHours(24))).thenReturn(true);
        doThrow(new RuntimeException("SMTP down")).when(emailService).sendVerificationEmail("a@b.com", "Alice", "t1");

        assertThatThrownBy(() -> consumer.onIdentityEvent(payload))
                .isInstanceOf(IllegalStateException.class);
        verify(redisTemplate).delete("blogs:notif:processed:e4");
    }

    @Test
    void ignoresUnhandledEventType() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.setIfAbsent("blogs:notif:processed:e5", "1", Duration.ofHours(24))).thenReturn(true);

        consumer.onIdentityEvent("{\"eventId\":\"e5\",\"eventType\":\"UNKNOWN\"}");

        verify(emailService, never()).sendWelcomeEmail(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any());
    }
}
