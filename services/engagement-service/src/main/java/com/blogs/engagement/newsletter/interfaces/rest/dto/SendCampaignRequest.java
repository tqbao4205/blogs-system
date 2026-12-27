package com.blogs.engagement.newsletter.interfaces.rest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.UUID;

/**
 * Request body cho API UC-72: Admin tạo & gửi chiến dịch Newsletter thủ công.
 */
public record SendCampaignRequest(
        UUID postId,
        @NotBlank @Size(max = 255) String subject,
        String postSlug,
        String excerpt
) {
}
