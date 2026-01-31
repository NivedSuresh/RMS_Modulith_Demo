package org.datamate.pos.rms_pos.presentation.rest.dto;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Response DTO for order operations.
 */
public record OrderResponse(
        UUID orderId,
        String customerName,
        BigDecimal totalAmount,
        String status
) {
}
