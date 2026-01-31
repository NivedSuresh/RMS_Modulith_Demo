package org.datamate.pos.rms_pos.domain.model;

/**
 * OrderStatus enum representing the lifecycle states of an order.
 */
public enum OrderStatus {
    PENDING,      // Order created but not yet accepted
    ACCEPTED,     // Order accepted and being processed
    COMPLETED,    // Order fulfilled
    CANCELLED     // Order cancelled
}
