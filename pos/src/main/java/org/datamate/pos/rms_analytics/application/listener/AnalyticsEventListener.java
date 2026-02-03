package org.datamate.pos.rms_analytics.application.listener;

import org.datamate.pos.rms_analytics.application.service.MetricsService;
import org.datamate.shared.events.InventoryUpdatedEvent;
import org.datamate.shared.events.OrderAcceptedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

/**
 * Event Listener for analytics tracking.
 * Demonstrates event multicasting - same events consumed by multiple modules.
 */
@Component
public class AnalyticsEventListener {

    private static final Logger log = LoggerFactory.getLogger(AnalyticsEventListener.class);

    private final MetricsService metricsService;

    public AnalyticsEventListener(MetricsService metricsService) {
        this.metricsService = metricsService;
    }

    @ApplicationModuleListener
    public void onOrderAccepted(OrderAcceptedEvent event) {
        log.info("Analytics module received OrderAcceptedEvent for order: {}", event.orderId());

        int itemCount = event.items().stream()
                .mapToInt(OrderAcceptedEvent.OrderItemDto::quantity)
                .sum();

        metricsService.recordOrder(event.acceptedAt().atZone(java.time.ZoneId.systemDefault()).toLocalDate(),
                event.totalAmount(), itemCount);

        log.info("Order metrics updated for date: {}", event.acceptedAt());
    }

    /**
     * Listens to inventory updates from the separate inventory microservice via
     * Kafka.
     * Note: This uses @KafkaListener (not @ApplicationModuleListener) because the
     * event
     * originates from a different microservice, not from within this modulith
     * application.
     */
    @KafkaListener(topics = "inventory.updated", groupId = "rms_analytics")
    public void onInventoryUpdated(InventoryUpdatedEvent event) {
        log.info("Analytics module received InventoryUpdatedEvent for product: {}", event.productId());

        // Track inventory changes for analytics
        if (event.reason() == InventoryUpdatedEvent.UpdateReason.ORDER_FULFILLED) {
            log.info("Tracking inventory deduction for product {}: {} units",
                    event.productId(), Math.abs(event.quantityChanged()));
        }

        // Could track more metrics here like stock turnover rate, etc.
    }
}
