package org.datamate.pos.rms_inventory.application.service;

import org.datamate.pos.rms_inventory.application.port.out.InventoryRepository;
import org.datamate.pos.rms_inventory.domain.model.InventoryItem;
import org.datamate.shared.events.InventoryUpdatedEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Application Service for inventory operations.
 */
@Service
@Transactional
public class InventoryService {

    private final InventoryRepository inventoryRepository;
    private final ApplicationEventPublisher eventPublisher;

    public InventoryService(InventoryRepository inventoryRepository, ApplicationEventPublisher eventPublisher) {
        this.inventoryRepository = inventoryRepository;
        this.eventPublisher = eventPublisher;
    }

    public void deductStock(String productId, int quantity) {
        InventoryItem item = inventoryRepository.findByProductId(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found: " + productId));

        int previousQuantity = item.getQuantityInStock();
        item.deductStock(quantity);

        InventoryItem saved = inventoryRepository.save(item);

        // Publish inventory updated event
        InventoryUpdatedEvent event = new InventoryUpdatedEvent(
                saved.getProductId(),
                saved.getProductName(),
                previousQuantity,
                saved.getQuantityInStock(),
                -quantity,
                InventoryUpdatedEvent.UpdateReason.ORDER_FULFILLED,
                saved.getLastUpdated()
        );

        eventPublisher.publishEvent(event);
    }

    public void addStock(String productId, int quantity) {
        InventoryItem item = inventoryRepository.findByProductId(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found: " + productId));

        int previousQuantity = item.getQuantityInStock();
        item.addStock(quantity);

        InventoryItem saved = inventoryRepository.save(item);

        // Publish inventory updated event
        InventoryUpdatedEvent event = new InventoryUpdatedEvent(
                saved.getProductId(),
                saved.getProductName(),
                previousQuantity,
                saved.getQuantityInStock(),
                quantity,
                InventoryUpdatedEvent.UpdateReason.STOCK_REPLENISHMENT,
                saved.getLastUpdated()
        );

        eventPublisher.publishEvent(event);
    }

    public InventoryItem createInventoryItem(String productId, String productName, int initialStock) {
        if (inventoryRepository.existsByProductId(productId)) {
            throw new IllegalArgumentException("Inventory item already exists for product: " + productId);
        }

        InventoryItem item = InventoryItem.create(productId, productName, initialStock);
        return inventoryRepository.save(item);
    }
}
