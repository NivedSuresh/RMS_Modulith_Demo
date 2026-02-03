package org.datamate.pos.rms_inventory.application.listener;

import org.datamate.pos.rms_inventory.application.service.InventoryService;
import org.datamate.shared.events.OrderAcceptedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

/**
 * Event Listener for OrderAcceptedEvent.
 * Demonstrates event-driven communication between modules.
 * Uses @ApplicationModuleListener for Spring Modulith integration.
 */
@Component
public class OrderEventListener {

    private static final Logger log = LoggerFactory.getLogger(OrderEventListener.class);

    private final InventoryService inventoryService;

    public OrderEventListener(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @KafkaListener(topics = "order.accepted", groupId = "rms_inventory")
    public void onOrderAccepted(OrderAcceptedEvent event) {
        log.info("Inventory module received OrderAcceptedEvent for order: {}", event.orderId());

        // Deduct stock for each item in the order
        event.items().forEach(item -> {
            try {
                log.info("Deducting {} units of product {} from inventory",
                        item.quantity(), item.productId());

                inventoryService.deductStock(item.productId(), item.quantity());

                log.info("Successfully deducted stock for product {}", item.productId());
            } catch (Exception e) {
                log.error("Failed to deduct stock for product {}: {}",
                        item.productId(), e.getMessage(), e);
                // In a real system, you might want to implement compensation logic here
                // or publish a failure event
            }
        });

        log.info("Inventory processing completed for order: {}", event.orderId());
    }
}
