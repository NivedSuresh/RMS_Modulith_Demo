package org.datamate.shared.events;

import org.springframework.modulith.events.Externalized;

import java.io.Serializable;
import java.time.Instant;

/**
 * Domain event published when inventory is updated.
 * This event is externalized to Kafka and triggers notifications and analytics.
 */
@Externalized("inventory.updated::#{#this.productId}")
public record InventoryUpdatedEvent(
        String productId,
        String productName,
        int previousQuantity,
        int newQuantity,
        int quantityChanged,
        UpdateReason reason,
        Instant updatedAt
) implements Serializable {

    public enum UpdateReason {
        ORDER_FULFILLED,
        STOCK_REPLENISHMENT,
        MANUAL_ADJUSTMENT,
        DAMAGED_GOODS
    }

    public boolean isLowStock() {
        return newQuantity < 10;
    }
}
