package org.datamate.pos.rms_notification.application.listener;

import org.datamate.pos.rms_notification.application.service.NotificationService;
import org.datamate.pos.rms_notification.domain.model.NotificationType;
import org.datamate.shared.events.InventoryUpdatedEvent;
import org.datamate.shared.events.OrderAcceptedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

/**
 * Event Listener for notification triggers.
 * Demonstrates event multicasting - listens to multiple event types.
 */
@Component
public class NotificationEventListener {

    private static final Logger log = LoggerFactory.getLogger(NotificationEventListener.class);

    private final NotificationService notificationService;

    public NotificationEventListener(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @ApplicationModuleListener
    public void onOrderAccepted(OrderAcceptedEvent event) {
        log.info("Notification module received OrderAcceptedEvent for order: {}", event.orderId());

        String title = "Order Accepted";
        String message = String.format("Order %s for customer %s has been accepted. Total: %s",
                event.orderId(), event.customerName(), event.totalAmount());

        notificationService.createNotification(
                NotificationType.ORDER_ACCEPTED,
                title,
                message,
                event.customerName());

        log.info("Notification created for order acceptance: {}", event.orderId());
    }

    /**
     * Listens to inventory updates from the separate inventory microservice via
     * Kafka.
     * Note: This uses @KafkaListener (not @ApplicationModuleListener) because the
     * event
     * originates from a different microservice, not from within this modulith
     * application.
     */
    @KafkaListener(topics = "inventory.updated", groupId = "rms_notification")
    public void onInventoryUpdated(InventoryUpdatedEvent event) {
        log.info("Notification module received InventoryUpdatedEvent for product: {}", event.productId());

        // Check if low stock notification is needed
        if (event.isLowStock()) {
            String title = "Low Stock Alert";
            String message = String.format("Product %s (%s) is running low. Current stock: %d units",
                    event.productName(), event.productId(), event.newQuantity());

            notificationService.createNotification(
                    NotificationType.INVENTORY_LOW_STOCK,
                    title,
                    message,
                    "inventory-manager@rms.com");

            log.warn("Low stock notification created for product: {}", event.productId());
        } else {
            log.info("Inventory updated for product {}: {} -> {} units",
                    event.productId(), event.previousQuantity(), event.newQuantity());
        }
    }
}
