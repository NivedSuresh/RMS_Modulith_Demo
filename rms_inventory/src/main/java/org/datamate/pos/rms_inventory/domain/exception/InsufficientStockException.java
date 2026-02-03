package org.datamate.pos.rms_inventory.domain.exception;

/**
 * Domain exception thrown when there is insufficient stock for an operation.
 */
public class InsufficientStockException extends RuntimeException {

    public InsufficientStockException(String message) {
        super(message);
    }

    public InsufficientStockException(String message, Throwable cause) {
        super(message, cause);
    }
}
