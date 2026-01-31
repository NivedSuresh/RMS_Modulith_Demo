package org.datamate.pos.rms_pos.infrastructure.persistence;

import org.datamate.pos.rms_pos.application.port.out.OrderRepository;
import org.datamate.pos.rms_pos.domain.model.Order;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

/**
 * Adapter implementing the OrderRepository port.
 * Bridges the application layer with JPA persistence.
 */
@Component
public class OrderRepositoryAdapter implements OrderRepository {

    private final OrderJpaRepository jpaRepository;
    private final OrderMapper mapper;

    public OrderRepositoryAdapter(OrderJpaRepository jpaRepository, OrderMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Order save(Order order) {
        OrderJpaEntity entity = mapper.toJpaEntity(order);
        OrderJpaEntity saved = jpaRepository.save(entity);
        return mapper.toDomainModel(saved);
    }

    @Override
    public Optional<Order> findById(UUID orderId) {
        return jpaRepository.findById(orderId)
                .map(mapper::toDomainModel);
    }

    @Override
    public boolean existsById(UUID orderId) {
        return jpaRepository.existsById(orderId);
    }
}
