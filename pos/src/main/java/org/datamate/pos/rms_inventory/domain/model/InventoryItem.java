package org.datamate.pos.rms_inventory.domain.model;

import org.datamate.pos.rms_inventory.domain.exception.InsufficientStockException;

import java.time.Instant;
import java.util.UUID;

/**
 * InventoryItem Aggregate Root - represents a product's inventory.
 * Contains business logic for stock management.
 */
public class InventoryItem {

    private final UUID id;
    private final String productId;
    private final String productName;
    private int quantityInStock;
    private int reservedQuantity;
    private Instant lastUpdated;

    private InventoryItem(UUID id, String productId, String productName, int quantityInStock, int reservedQuantity) {
        this.id = id;
        this.productId = validateProductId(productId);
        this.productName = validateProductName(productName);
        this.quantityInStock = quantityInStock;
        this.reservedQuantity = reservedQuantity;
        this.lastUpdated = Instant.now();
    }

    public static InventoryItem create(String productId, String productName, int initialStock) {
        if (initialStock < 0) {
            throw new IllegalArgumentException("Initial stock cannot be negative");
        }
        return new InventoryItem(UUID.randomUUID(), productId, productName, initialStock, 0);
    }

    public static InventoryItem reconstitute(UUID id, String productId, String productName,
                                             int quantityInStock, int reservedQuantity, Instant lastUpdated) {
        InventoryItem item = new InventoryItem(id, productId, productName, quantityInStock, reservedQuantity);
        item.lastUpdated = lastUpdated;
        return item;
    }

    public int deductStock(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity to deduct must be positive");
        }

        if (getAvailableQuantity() < quantity) {
            throw new InsufficientStockException(
                    String.format("Insufficient stock for product %s. Available: %d, Requested: %d",
                            productId, getAvailableQuantity(), quantity)
            );
        }

        int previousQuantity = quantityInStock;
        quantityInStock -= quantity;
        lastUpdated = Instant.now();
        return previousQuantity;
    }

    public void addStock(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity to add must be positive");
        }
        quantityInStock += quantity;
        lastUpdated = Instant.now();
    }

    public void reserveStock(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity to reserve must be positive");
        }
        if (getAvailableQuantity() < quantity) {
            throw new org.datamate.pos.rms_inventory.domain.exception.InsufficientStockException(
                    "Insufficient available stock to reserve"
            );
        }
        reservedQuantity += quantity;
        lastUpdated = Instant.now();
    }

    public void releaseReservedStock(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity to release must be positive");
        }
        if (reservedQuantity < quantity) {
            throw new IllegalArgumentException("Cannot release more than reserved quantity");
        }
        reservedQuantity -= quantity;
        lastUpdated = Instant.now();
    }

    public int getAvailableQuantity() {
        return quantityInStock - reservedQuantity;
    }

    public boolean isLowStock(int threshold) {
        return getAvailableQuantity() < threshold;
    }

    private String validateProductId(String productId) {
        if (productId == null || productId.trim().isEmpty()) {
            throw new IllegalArgumentException("Product ID cannot be empty");
        }
        return productId.trim();
    }

    private String validateProductName(String productName) {
        if (productName == null || productName.trim().isEmpty()) {
            throw new IllegalArgumentException("Product name cannot be empty");
        }
        return productName.trim();
    }

    // Getters
    public UUID getId() {
        return id;
    }

    public String getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public int getQuantityInStock() {
        return quantityInStock;
    }

    public int getReservedQuantity() {
        return reservedQuantity;
    }

    public Instant getLastUpdated() {
        return lastUpdated;
    }
}
