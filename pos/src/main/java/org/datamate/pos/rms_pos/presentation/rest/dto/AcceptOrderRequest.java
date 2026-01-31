package org.datamate.pos.rms_pos.presentation.rest.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * Request DTO for accepting an order.
 */
public record AcceptOrderRequest(
        String customerName,
        List<OrderItemRequest> items
) {
    public record OrderItemRequest(
            String productId,
            String productName,
            int quantity,
            BigDecimal unitPrice
    ) {
    }
}
