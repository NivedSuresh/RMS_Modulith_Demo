package org.datamate.pos.rms_pos.infrastructure.persistence;

import org.datamate.pos.rms_pos.domain.model.Order;
import org.datamate.pos.rms_pos.domain.model.OrderItem;
import org.datamate.pos.rms_pos.domain.model.OrderStatus;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

/**
 * Mapper between domain model and JPA entities.
 * Handles the translation between hexagonal architecture layers.
 */
@Component
public class OrderMapper {

    public OrderJpaEntity toJpaEntity(Order order) {
        OrderJpaEntity entity = new OrderJpaEntity();
        entity.setOrderId(order.getOrderId());
        entity.setCustomerName(order.getCustomerName());
        entity.setStatus(mapStatus(order.getStatus()));
        entity.setCreatedAt(order.getCreatedAt());
        entity.setAcceptedAt(order.getAcceptedAt());

        // Map items
        order.getItems().forEach(item -> {
            OrderItemJpaEntity itemEntity = new OrderItemJpaEntity(
                    item.getProductId(),
                    item.getProductName(),
                    item.getQuantity(),
                    item.getUnitPrice()
            );
            entity.addItem(itemEntity);
        });

        return entity;
    }

    public Order toDomainModel(OrderJpaEntity entity) {
        return Order.reconstitute(
                entity.getOrderId(),
                entity.getCustomerName(),
                entity.getItems().stream()
                        .map(item -> new OrderItem(
                                item.getProductId(),
                                item.getProductName(),
                                item.getQuantity(),
                                item.getUnitPrice()
                        ))
                        .collect(Collectors.toList()),
                mapStatus(entity.getStatus()),
                entity.getCreatedAt(),
                entity.getAcceptedAt()
        );
    }

    private OrderJpaEntity.OrderStatusJpa mapStatus(OrderStatus status) {
        return OrderJpaEntity.OrderStatusJpa.valueOf(status.name());
    }

    private OrderStatus mapStatus(OrderJpaEntity.OrderStatusJpa status) {
        return OrderStatus.valueOf(status.name());
    }
}
