package org.datamate.pos.rms_pos.domain.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * Order Aggregate Root - represents a customer order in the POS system.
 * This is the domain model following DDD principles.
 */
public class Order {

    private final UUID orderId;
    private final String customerName;
    private final List<OrderItem> items;
    private OrderStatus status;
    private final Instant createdAt;
    private Instant acceptedAt;

    private Order(UUID orderId, String customerName, List<OrderItem> items) {
        this.orderId = orderId;
        this.customerName = validateCustomerName(customerName);
        this.items = new ArrayList<>(items);
        this.status = OrderStatus.PENDING;
        this.createdAt = Instant.now();
        validateOrder();
    }

    public static Order create(String customerName, List<OrderItem> items) {
        return new Order(UUID.randomUUID(), customerName, items);
    }

    public static Order reconstitute(UUID orderId, String customerName, List<OrderItem> items,
                                     OrderStatus status, Instant createdAt, Instant acceptedAt) {
        Order order = new Order(orderId, customerName, items);
        order.status = status;
        order.acceptedAt = acceptedAt;
        return order;
    }

    public void accept() {
        if (status != OrderStatus.PENDING) {
            throw new IllegalStateException("Only pending orders can be accepted");
        }
        this.status = OrderStatus.ACCEPTED;
        this.acceptedAt = Instant.now();
    }

    public void complete() {
        if (status != OrderStatus.ACCEPTED) {
            throw new IllegalStateException("Only accepted orders can be completed");
        }
        this.status = OrderStatus.COMPLETED;
    }

    public void cancel() {
        if (status == OrderStatus.COMPLETED) {
            throw new IllegalStateException("Completed orders cannot be cancelled");
        }
        this.status = OrderStatus.CANCELLED;
    }

    public BigDecimal calculateTotal() {
        return items.stream()
                .map(OrderItem::getLineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private void validateOrder() {
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Order must have at least one item");
        }
        if (items.stream().anyMatch(item -> item.getQuantity() <= 0)) {
            throw new IllegalArgumentException("All items must have positive quantity");
        }
    }

    private String validateCustomerName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Customer name cannot be empty");
        }
        return name.trim();
    }

    // Getters
    public UUID getOrderId() {
        return orderId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public List<OrderItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public OrderStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getAcceptedAt() {
        return acceptedAt;
    }

    public boolean isPending() {
        return status == OrderStatus.PENDING;
    }

    public boolean isAccepted() {
        return status == OrderStatus.ACCEPTED;
    }
}
