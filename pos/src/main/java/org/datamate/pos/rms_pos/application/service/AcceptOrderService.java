package org.datamate.pos.rms_pos.application.service;

import org.datamate.pos.rms_pos.application.port.in.AcceptOrderUseCase;
import org.datamate.pos.rms_pos.application.port.out.OrderRepository;
import org.datamate.pos.rms_pos.domain.model.Order;
import org.datamate.pos.rms_pos.domain.model.OrderItem;
import org.datamate.shared.events.OrderAcceptedEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Application Service implementing the AcceptOrder use case.
 * Orchestrates the order acceptance process and publishes domain events.
 */
@Service
@Transactional
public class AcceptOrderService implements AcceptOrderUseCase {

    private final OrderRepository orderRepository;
    private final ApplicationEventPublisher eventPublisher;

    public AcceptOrderService(OrderRepository orderRepository, ApplicationEventPublisher eventPublisher) {
        this.orderRepository = orderRepository;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public OrderResult acceptOrder(AcceptOrderCommand command) {
        // Convert command to domain model
        List<OrderItem> orderItems = command.items().stream()
                .map(item -> new OrderItem(
                        item.productId(),
                        item.productName(),
                        item.quantity(),
                        item.unitPrice()
                ))
                .collect(Collectors.toList());

        // Create and accept order
        Order order = Order.create(command.customerName(), orderItems);
        order.accept();

        // Persist order
        Order savedOrder = orderRepository.save(order);

        // Publish domain event (Spring Modulith will handle outbox pattern)
        OrderAcceptedEvent event = new OrderAcceptedEvent(
                savedOrder.getOrderId(),
                savedOrder.getCustomerName(),
                savedOrder.getItems().stream()
                        .map(item -> new OrderAcceptedEvent.OrderItemDto(
                                item.getProductId(),
                                item.getProductName(),
                                item.getQuantity(),
                                item.getUnitPrice()
                        ))
                        .collect(Collectors.toList()),
                savedOrder.calculateTotal(),
                savedOrder.getAcceptedAt()
        );

        eventPublisher.publishEvent(event);

        // Return result
        return new OrderResult(
                savedOrder.getOrderId(),
                savedOrder.getCustomerName(),
                savedOrder.calculateTotal(),
                savedOrder.getStatus().name()
        );
    }
}
