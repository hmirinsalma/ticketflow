package com.ticketflow.notificationservice.services;

import com.ticketflow.notificationservice.entities.Notification;
import com.ticketflow.notificationservice.entities.NotificationChannel;
import com.ticketflow.notificationservice.entities.NotificationStatus;
import java.util.List;

public interface NotificationService {

    Notification sendNotification(Long recipientId, String recipientEmail,
                                 NotificationChannel channel, String eventType,
                                 String subject, String content);

    Notification getNotificationById(Long id);

    List<Notification> getNotificationsByRecipient(Long recipientId);

    List<Notification> getNotificationsByStatus(NotificationStatus status);

    void retryFailedNotifications();
}
