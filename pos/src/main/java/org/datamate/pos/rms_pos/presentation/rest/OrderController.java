package org.datamate.pos.rms_pos.presentation.rest;

import org.datamate.pos.rms_pos.application.port.in.AcceptOrderUseCase;
import org.datamate.pos.rms_pos.presentation.rest.dto.AcceptOrderRequest;
import org.datamate.pos.rms_pos.presentation.rest.dto.OrderResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.stream.Collectors;

/**
 * REST Controller for Order operations.
 * Presentation layer adapter for the POS module.
 */
@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final AcceptOrderUseCase acceptOrderUseCase;

    public OrderController(AcceptOrderUseCase acceptOrderUseCase) {
        this.acceptOrderUseCase = acceptOrderUseCase;
    }

    @PostMapping("/accept")
    public ResponseEntity<OrderResponse> acceptOrder(@RequestBody AcceptOrderRequest request) {
        // Convert DTO to command
        AcceptOrderUseCase.AcceptOrderCommand command = new AcceptOrderUseCase.AcceptOrderCommand(
                request.customerName(),
                request.items().stream()
                        .map(item -> new AcceptOrderUseCase.AcceptOrderCommand.OrderItemCommand(
                                item.productId(),
                                item.productName(),
                                item.quantity(),
                                item.unitPrice()
                        ))
                        .collect(Collectors.toList())
        );

        // Execute use case
        AcceptOrderUseCase.OrderResult result = acceptOrderUseCase.acceptOrder(command);

        // Convert result to response DTO
        OrderResponse response = new OrderResponse(
                result.orderId(),
                result.customerName(),
                result.totalAmount(),
                result.status()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
