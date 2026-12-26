package com.banking.notification.controller;

import com.banking.notification.service.NotificationService;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService service;

    public NotificationController(
        NotificationService service
    ) {
        this.service = service;
    }

    @GetMapping("/me")
    public List<Map<String, Object>> getMyNotifications(
        @AuthenticationPrincipal Jwt jwt
    ) {
        return service.getMyNotifications(
            jwt.getTokenValue());
    }

    @GetMapping("/unread-count")
    public Map<String, Long> unreadCount(
        @AuthenticationPrincipal Jwt jwt
    ) {
        return service.getUnreadCount(
            jwt.getTokenValue());
    }

    @PatchMapping("/{id}/read")
    public Map<String, String> markAsRead(
        @AuthenticationPrincipal Jwt jwt,
        @PathVariable Long id
    ) {
        return service.markAsRead(
            jwt.getTokenValue(), id);
    }

    @PatchMapping("/read-all")
    public Map<String, Object> markAllAsRead(
        @AuthenticationPrincipal Jwt jwt
    ) {
        return service.markAllAsRead(
            jwt.getTokenValue());
    }

    @GetMapping("/admin/all")
    public List<Map<String, Object>> getAll() {
        return service.getAllNotifications();
    }
}
