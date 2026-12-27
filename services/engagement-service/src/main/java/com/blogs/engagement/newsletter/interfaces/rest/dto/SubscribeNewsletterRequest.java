package com.blogs.engagement.newsletter.interfaces.rest.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * Request body cho API UC-26: đăng ký nhận bản tin Newsletter.
 */
public record SubscribeNewsletterRequest(
        /** Địa chỉ email người đăng ký. */
        @NotBlank @Email String email
) {
}
