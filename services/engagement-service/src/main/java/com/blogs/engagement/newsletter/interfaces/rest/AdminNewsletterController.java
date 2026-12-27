package com.blogs.engagement.newsletter.interfaces.rest;

import com.blogs.common.web.ApiResponse;
import com.blogs.engagement.newsletter.application.usecase.ListSubscribersUseCase;
import com.blogs.engagement.newsletter.domain.model.SubscriberStatus;
import com.blogs.engagement.newsletter.interfaces.rest.dto.SubscriberResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST Controller quản trị Newsletter dành cho Admin (UC-66, UC-67, UC-68, UC-72).
 */
@RestController
@RequestMapping("/api/v1/admin/newsletter")
@RequiredArgsConstructor
public class AdminNewsletterController {

    /** Use case UC-66: xem danh sách subscriber. */
    private final ListSubscribersUseCase listSubscribersUseCase;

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
}
