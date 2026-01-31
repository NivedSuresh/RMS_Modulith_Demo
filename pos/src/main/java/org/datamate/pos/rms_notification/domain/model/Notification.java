package org.datamate.pos.rms_notification.domain.model;

import java.time.Instant;
import java.util.UUID;

/**
 * Notification Aggregate Root - represents a notification to be sent.
 */
public class Notification {

    private final UUID id;
    private final NotificationType type;
    private final String title;
    private final String message;
    private final String recipient;
    private NotificationStatus status;
    private final Instant createdAt;
    private Instant sentAt;

    private Notification(UUID id, NotificationType type, String title, String message, String recipient) {
        this.id = id;
        this.type = type;
        this.title = title;
        this.message = message;
        this.recipient = recipient;
        this.status = NotificationStatus.PENDING;
        this.createdAt = Instant.now();
    }

    public static Notification create(NotificationType type, String title, String message, String recipient) {
        return new Notification(UUID.randomUUID(), type, title, message, recipient);
    }

    public static Notification reconstitute(UUID id, NotificationType type, String title, String message,
                                           String recipient, NotificationStatus status, Instant createdAt, Instant sentAt) {
        Notification notification = new Notification(id, type, title, message, recipient);
        notification.status = status;
        notification.sentAt = sentAt;
        return notification;
    }

    public void markAsSent() {
        this.status = NotificationStatus.SENT;
        this.sentAt = Instant.now();
    }

    public void markAsFailed() {
        this.status = NotificationStatus.FAILED;
    }

    // Getters
    public UUID getId() {
        return id;
    }

    public NotificationType getType() {
        return type;
    }

    public String getTitle() {
        return title;
    }

    public String getMessage() {
        return message;
    }

    public String getRecipient() {
        return recipient;
    }

    public NotificationStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getSentAt() {
        return sentAt;
    }
}
