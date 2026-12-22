package com.blogs.notification.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${app.mail.from:noreply@blogs.local}")
    private String fromAddress;

    @Value("${app.mail.frontend-url:http://localhost:3000}")
    private String frontendUrl;

    public void sendWelcomeEmail(String to, String displayName) {
        send(
                to,
                "Welcome to Blogs System",
                "Hi " + displayName + ",\n\nWelcome to Blogs System! Your account has been created."
        );
    }

    public void sendVerificationEmail(String to, String displayName, String token) {
        String link = frontendUrl + "/auth/verify-email?token=" + token;
        send(
                to,
                "Verify your email address",
                "Hi " + displayName + ",\n\nPlease verify your email by opening this link (valid for 24 hours):\n" + link
        );
    }

    public void sendPasswordResetEmail(String to, String displayName, String token, boolean isAdmin) {
        String link = frontendUrl + "/auth/reset-password?token=" + token;
        String warning = isAdmin ? "\n\n[SECURITY ALERT] A password reset was requested for your Admin account." : "";
        send(
                to,
                "Reset your password",
                "Hi " + displayName + ",\n\nReset your password using this link (valid for 30 minutes):\n" + link + warning
        );
    }

    private void send(String to, String subject, String body) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromAddress);
        message.setTo(to);
        message.setSubject(subject);
        message.setText(body);
        mailSender.send(message);
        log.info("Email sent to={} subject={}", to, subject);
    }
}
