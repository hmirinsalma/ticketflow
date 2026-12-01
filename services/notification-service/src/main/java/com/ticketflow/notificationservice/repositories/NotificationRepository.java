package com.ticketflow.notificationservice.repositories;

import com.ticketflow.notificationservice.entities.Notification;
import com.ticketflow.notificationservice.entities.NotificationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    List<Notification> findByRecipientId(Long recipientId);

    List<Notification> findByStatus(NotificationStatus status);

    List<Notification> findByEventType(String eventType);

    List<Notification> findByRecipientIdAndStatus(Long recipientId, NotificationStatus status);

    List<Notification> findByStatusAndRetryCountLessThan(NotificationStatus status, Integer maxRetries);
}
