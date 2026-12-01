package com.ticketflow.notificationservice.services;

import com.ticketflow.notificationservice.entities.Notification;
import com.ticketflow.notificationservice.entities.NotificationChannel;
import com.ticketflow.notificationservice.entities.NotificationStatus;
import com.ticketflow.notificationservice.repositories.NotificationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final EmailService emailService;

    public NotificationServiceImpl(NotificationRepository notificationRepository,
                                  EmailService emailService) {
        this.notificationRepository = notificationRepository;
        this.emailService = emailService;
    }

    @Override
    public Notification sendNotification(Long recipientId, String recipientEmail,
                                        NotificationChannel channel, String eventType,
                                        String subject, String content) {
        Notification notification = new Notification(
            recipientId, recipientEmail, channel, eventType, subject, content
        );
        notification = notificationRepository.save(notification);

        try {
            if (channel == NotificationChannel.EMAIL) {
                emailService.sendEmail(recipientEmail, subject, content);
            }
            notification.setStatus(NotificationStatus.SENT);
            notification.setSentAt(LocalDateTime.now());
        } catch (Exception e) {
            notification.setStatus(NotificationStatus.FAILED);
            notification.setErrorMessage(e.getMessage());
        }

        return notificationRepository.save(notification);
    }

    @Override
    public Notification getNotificationById(Long id) {
        return notificationRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Notification not found with id: " + id));
    }

    @Override
    public List<Notification> getNotificationsByRecipient(Long recipientId) {
        return notificationRepository.findByRecipientId(recipientId);
    }

    @Override
    public List<Notification> getNotificationsByStatus(NotificationStatus status) {
        return notificationRepository.findByStatus(status);
    }

    @Override
    public void retryFailedNotifications() {
        List<Notification> failedNotifications =
            notificationRepository.findByStatusAndRetryCountLessThan(NotificationStatus.FAILED, 3);

        for (Notification notification : failedNotifications) {
            try {
                if (notification.getChannel() == NotificationChannel.EMAIL) {
                    emailService.sendEmail(
                        notification.getRecipientEmail(),
                        notification.getSubject(),
                        notification.getContent()
                    );
                }
                notification.setStatus(NotificationStatus.SENT);
                notification.setSentAt(LocalDateTime.now());
            } catch (Exception e) {
                notification.setRetryCount(notification.getRetryCount() + 1);
                notification.setErrorMessage(e.getMessage());
            }
            notificationRepository.save(notification);
        }
    }
}
