package org.datamate.pos.rms_notification.application.service;

import org.datamate.pos.rms_notification.application.port.out.NotificationRepository;
import org.datamate.pos.rms_notification.domain.model.Notification;
import org.datamate.pos.rms_notification.domain.model.NotificationType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Application Service for notification operations.
 */
@Service
@Transactional
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    private final NotificationRepository notificationRepository;

    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    public Notification createNotification(NotificationType type, String title, String message, String recipient) {
        Notification notification = Notification.create(type, title, message, recipient);

        // Save notification
        Notification saved = notificationRepository.save(notification);

        // Simulate sending notification (in real system, this would integrate with email/SMS service)
        sendNotification(saved);

        return saved;
    }

    private void sendNotification(Notification notification) {
        try {
            // Simulate notification sending
            log.info("Sending notification [{}] to {}: {}",
                    notification.getType(), notification.getRecipient(), notification.getTitle());

            // In a real system, this would call an external service (email, SMS, push notification, etc.)
            // For demo purposes, we just log it

            notification.markAsSent();
            notificationRepository.save(notification);

            log.info("Notification sent successfully: {}", notification.getId());
        } catch (Exception e) {
            log.error("Failed to send notification: {}", notification.getId(), e);
            notification.markAsFailed();
            notificationRepository.save(notification);
        }
    }
}
