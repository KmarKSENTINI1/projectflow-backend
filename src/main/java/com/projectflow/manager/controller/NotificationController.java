package com.projectflow.manager.controller;

import com.projectflow.manager.entity.Notification;
import com.projectflow.manager.security.SecurityUtils;
import com.projectflow.manager.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    public ResponseEntity<List<Notification>> getMyNotifications() {
        String email = SecurityUtils.getCurrentUserEmail();
        return ResponseEntity.ok(notificationService.getMyNotifications(email));
    }

    @GetMapping("/unread-count")
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    public ResponseEntity<Map<String, Long>> getUnreadCount() {
        String email = SecurityUtils.getCurrentUserEmail();
        long count = notificationService.getUnreadCount(email);
        return ResponseEntity.ok(Map.of("count", count));
    }

    @PutMapping("/{id}/read")
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    public ResponseEntity<Void> markAsRead(@PathVariable Long id) {
        String email = SecurityUtils.getCurrentUserEmail();
        notificationService.markAsRead(id, email);
        return ResponseEntity.noContent().build();
    }
}
