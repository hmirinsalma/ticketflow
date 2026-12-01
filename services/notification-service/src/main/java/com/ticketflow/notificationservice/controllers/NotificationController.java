package com.ticketflow.notificationservice.controllers;

import com.ticketflow.notificationservice.dto.NotificationRequest;
import com.ticketflow.notificationservice.dto.NotificationResponse;
import com.ticketflow.notificationservice.entities.Notification;
import com.ticketflow.notificationservice.entities.NotificationStatus;
import com.ticketflow.notificationservice.services.NotificationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @PostMapping
    public ResponseEntity<NotificationResponse> sendNotification(@Valid @RequestBody NotificationRequest request) {
        Notification notification = notificationService.sendNotification(
            request.getRecipientId(), request.getRecipientEmail(),
            request.getChannel(), request.getEventType(),
            request.getSubject(), request.getContent()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(new NotificationResponse(notification));
    }

    @GetMapping("/{id}")
    public ResponseEntity<NotificationResponse> getNotificationById(@PathVariable Long id) {
        Notification notification = notificationService.getNotificationById(id);
        return ResponseEntity.ok(new NotificationResponse(notification));
    }

    @GetMapping("/recipient/{recipientId}")
    public ResponseEntity<List<NotificationResponse>> getNotificationsByRecipient(@PathVariable Long recipientId) {
        List<Notification> notifications = notificationService.getNotificationsByRecipient(recipientId);
        List<NotificationResponse> response = notifications.stream()
            .map(NotificationResponse::new)
            .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<NotificationResponse>> getNotificationsByStatus(@PathVariable NotificationStatus status) {
        List<Notification> notifications = notificationService.getNotificationsByStatus(status);
        List<NotificationResponse> response = notifications.stream()
            .map(NotificationResponse::new)
            .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/retry-failed")
    public ResponseEntity<String> retryFailedNotifications() {
        notificationService.retryFailedNotifications();
        return ResponseEntity.ok("Retry process initiated for failed notifications");
    }
}
