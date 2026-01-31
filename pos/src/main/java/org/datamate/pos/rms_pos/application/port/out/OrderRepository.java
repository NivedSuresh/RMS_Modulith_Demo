package org.datamate.pos.rms_pos.application.port.out;

import org.datamate.pos.rms_pos.domain.model.Order;

import java.util.Optional;
import java.util.UUID;

/**
 * Output Port for Order persistence.
 * This interface will be implemented by the infrastructure layer.
 */
public interface OrderRepository {

    Order save(Order order);

    Optional<Order> findById(UUID orderId);

    boolean existsById(UUID orderId);
}
