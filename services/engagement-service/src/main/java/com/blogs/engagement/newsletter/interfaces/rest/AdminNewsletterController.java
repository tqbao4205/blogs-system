package com.blogs.engagement.newsletter.interfaces.rest;

import com.blogs.common.web.ApiResponse;
import com.blogs.engagement.newsletter.application.query.CampaignResult;
import com.blogs.engagement.newsletter.application.usecase.ListCampaignsUseCase;
import com.blogs.engagement.newsletter.application.usecase.ListSubscribersUseCase;
import com.blogs.engagement.newsletter.application.usecase.RetryCampaignUseCase;
import com.blogs.engagement.newsletter.application.usecase.SendNewsletterCampaignUseCase;
import com.blogs.engagement.newsletter.domain.model.SubscriberStatus;
import com.blogs.engagement.newsletter.interfaces.rest.dto.CampaignResponse;
import com.blogs.engagement.newsletter.interfaces.rest.dto.SendCampaignRequest;
import com.blogs.engagement.newsletter.interfaces.rest.dto.SubscriberResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/**
 * REST Controller quản trị Newsletter dành cho Admin (UC-66, UC-67, UC-68, UC-72).
 */
@RestController
@RequestMapping("/api/v1/admin/newsletter")
@RequiredArgsConstructor
public class AdminNewsletterController {

    /** Use case UC-66: xem danh sách subscriber. */
    private final ListSubscribersUseCase listSubscribersUseCase;
    /** Use case UC-67: xem lịch sử các chiến dịch Newsletter. */
    private final ListCampaignsUseCase listCampaignsUseCase;
    /** Use case UC-68: gửi lại chiến dịch Newsletter bị lỗi. */
    private final RetryCampaignUseCase retryCampaignUseCase;
    /** Use case UC-72: tạo và gửi chiến dịch Newsletter theo lô. */
    private final SendNewsletterCampaignUseCase sendNewsletterCampaignUseCase;

    /**
     * UC-66: Lấy danh sách người đăng ký Newsletter (lọc theo PENDING / ACTIVE / UNSUBSCRIBED nếu truyền status).
     */
    @GetMapping("/subscribers")
    @PreAuthorize("hasAuthority('newsletter:manage')")
    public ResponseEntity<ApiResponse<List<SubscriberResponse>>> listSubscribers(
            @RequestParam(required = false) SubscriberStatus status
    ) {
        List<SubscriberResponse> items = listSubscribersUseCase.execute(status).stream()
                .map(SubscriberResponse::from)
                .toList();
        return ResponseEntity.ok(ApiResponse.ok("Subscribers retrieved", items));
    }

    /**
     * UC-67: Lấy danh sách các chiến dịch Newsletter mới nhất lên đầu.
     */
    @GetMapping("/campaigns")
    @PreAuthorize("hasAuthority('newsletter:manage')")
    public ResponseEntity<ApiResponse<List<CampaignResponse>>> listCampaigns() {
        List<CampaignResponse> items = listCampaignsUseCase.execute().stream()
                .map(CampaignResponse::from)
                .toList();
        return ResponseEntity.ok(ApiResponse.ok("Newsletter campaigns retrieved", items));
    }

    /**
     * UC-72: Admin tạo và gửi chiến dịch Newsletter thủ công theo từng lô 50 subscriber ACTIVE.
     */
    @PostMapping("/campaigns")
    @PreAuthorize("hasAuthority('newsletter:manage')")
    public ResponseEntity<ApiResponse<CampaignResponse>> sendCampaign(@Valid @RequestBody SendCampaignRequest request) {
        CampaignResult result = sendNewsletterCampaignUseCase.execute(
                request.postId(),
                request.subject(),
                request.postSlug(),
                request.excerpt()
        );
        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body(ApiResponse.ok("Newsletter campaign queued", CampaignResponse.from(result)));
    }

    /**
     * UC-68: Admin gửi lại chiến dịch Newsletter đang ở trạng thái FAILED.
     */
    @PostMapping("/campaigns/{id}/retry")
    @PreAuthorize("hasAuthority('newsletter:manage')")
    public ResponseEntity<ApiResponse<CampaignResponse>> retryCampaign(@PathVariable UUID id) {
        CampaignResult result = retryCampaignUseCase.execute(id);
        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body(ApiResponse.ok("Newsletter campaign retry queued", CampaignResponse.from(result)));
    }
}
