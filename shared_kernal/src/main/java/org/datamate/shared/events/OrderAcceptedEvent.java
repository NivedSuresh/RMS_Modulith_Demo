package org.datamate.shared.events;

import org.springframework.modulith.events.Externalized;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Domain event published when an order is accepted in the POS system.
 * This event is externalized to Kafka for potential consumption by external
 * systems.
 */
@Externalized("order.accepted::#{#this.orderId}")public record OrderAcceptedEvent(UUID orderId,String customerName,List<OrderItemDto>items,BigDecimal totalAmount,Instant acceptedAt)implements Serializable{

public record OrderItemDto(String productId,String productName,int quantity,BigDecimal unitPrice)implements Serializable{}}
