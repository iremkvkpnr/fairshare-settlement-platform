package com.irem.fairshare.notification.controller;

import com.irem.fairshare.notification.dto.NotificationResponse;
import com.irem.fairshare.notification.dto.PreferenceRequest;
import com.irem.fairshare.notification.dto.PreferenceResponse;
import com.irem.fairshare.notification.service.NotificationService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping("/{userId}")
    public Page<NotificationResponse> list(@PathVariable UUID userId,
                                           @PageableDefault(size = 20) Pageable pageable) {
        return notificationService.list(userId, pageable).map(NotificationResponse::from);
    }

    @PostMapping("/{id}/read")
    public ResponseEntity<Void> markRead(@PathVariable UUID id) {
        notificationService.markRead(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{userId}/preferences")
    public PreferenceResponse getPreferences(@PathVariable UUID userId) {
        return PreferenceResponse.from(notificationService.getOrCreatePreferences(userId));
    }

    @PutMapping("/{userId}/preferences")
    public PreferenceResponse updatePreferences(@PathVariable UUID userId,
                                                @Valid @RequestBody PreferenceRequest request) {
        return PreferenceResponse.from(notificationService.updatePreferences(userId, request));
    }
}
