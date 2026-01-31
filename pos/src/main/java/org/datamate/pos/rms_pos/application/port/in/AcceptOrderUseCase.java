package org.datamate.pos.rms_pos.application.port.in;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/**
 * Input Port (Use Case) for accepting orders.
 * This is the interface that the presentation layer will use.
 */
public interface AcceptOrderUseCase {

    OrderResult acceptOrder(AcceptOrderCommand command);

    record AcceptOrderCommand(
            String customerName,
            List<OrderItemCommand> items
    ) {
        public record OrderItemCommand(
                String productId,
                String productName,
                int quantity,
                BigDecimal unitPrice
        ) {
        }
    }

    record OrderResult(
            UUID orderId,
            String customerName,
            BigDecimal totalAmount,
            String status
    ) {
    }
}
