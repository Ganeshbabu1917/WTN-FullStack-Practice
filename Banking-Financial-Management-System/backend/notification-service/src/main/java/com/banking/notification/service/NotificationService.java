package com.banking.notification.service;

import com.banking.notification.client.CustomerClient;
import com.banking.notification.dto.CustomerResponse;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import feign.FeignException;

import java.util.List;
import java.util.Map;

@Service
public class NotificationService {

    private final JdbcTemplate jdbc;
    private final CustomerClient customerClient;

    public NotificationService(
        JdbcTemplate jdbc,
        CustomerClient customerClient
    ) {
        this.jdbc = jdbc;
        this.customerClient = customerClient;
    }

    private Long customerId(String token) {

        CustomerResponse customer;

        try {
            customer = customerClient.getMyProfile(
                "Bearer " + token);
        } catch (FeignException ex) {

            HttpStatus status = switch (ex.status()) {
                case 401 -> HttpStatus.UNAUTHORIZED;
                case 403 -> HttpStatus.FORBIDDEN;
                case 404 -> HttpStatus.NOT_FOUND;
                default -> HttpStatus.SERVICE_UNAVAILABLE;
            };

            throw new ResponseStatusException(
                status, "Customer profile unavailable");
        }

        if (customer == null || customer.id() == null) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Customer profile not found");
        }

        if (!"ACTIVE".equals(customer.status())) {
            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Customer is not active");
        }

        return customer.id();
    }

    public List<Map<String, Object>> getMyNotifications(
        String token
    ) {
        return jdbc.queryForList("""
            SELECT
                id,
                transaction_reference AS transactionReference,
                notification_type AS notificationType,
                title,
                message,
                channel,
                status,
                created_at AS createdAt,
                read_at AS readAt
            FROM notifications
            WHERE customer_id = ?
            ORDER BY id DESC
            """, customerId(token));
    }

    public Map<String, Long> getUnreadCount(String token) {

        Long count = jdbc.queryForObject("""
            SELECT COUNT(*)
            FROM notifications
            WHERE customer_id = ?
            AND status = 'UNREAD'
            """, Long.class, customerId(token));

        return Map.of("unreadCount", count);
    }

    @Transactional
    public Map<String, String> markAsRead(
        String token, Long id
    ) {
        Long customerId = customerId(token);

        Long count = jdbc.queryForObject("""
            SELECT COUNT(*)
            FROM notifications
            WHERE id = ? AND customer_id = ?
            """, Long.class, id, customerId);

        if (count == null || count == 0) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Notification not found");
        }

        jdbc.update("""
            UPDATE notifications
            SET status = 'READ',
                read_at = NOW()
            WHERE id = ?
            AND customer_id = ?
            AND status = 'UNREAD'
            """, id, customerId);

        return Map.of(
            "message", "Notification marked as read");
    }

    @Transactional
    public Map<String, Object> markAllAsRead(String token) {

        int updated = jdbc.update("""
            UPDATE notifications
            SET status = 'READ',
                read_at = NOW()
            WHERE customer_id = ?
            AND status = 'UNREAD'
            """, customerId(token));

        return Map.of(
            "message", "Notifications marked as read",
            "updated", updated
        );
    }

    public List<Map<String, Object>> getAllNotifications() {
        return jdbc.queryForList("""
            SELECT
                id,
                customer_id AS customerId,
                transaction_reference AS transactionReference,
                notification_type AS notificationType,
                title,
                message,
                channel,
                status,
                created_at AS createdAt,
                read_at AS readAt
            FROM notifications
            ORDER BY id DESC
            """);
    }
}
