package org.datamate.pos.rms_notification.domain.model;

/**
 * Notification types supported by the system.
 */
public enum NotificationType {
    ORDER_ACCEPTED,
    ORDER_COMPLETED,
    INVENTORY_LOW_STOCK,
    INVENTORY_OUT_OF_STOCK,
    INVENTORY_REPLENISHED
}
