package com.ecommerce.productservice.exception;

/** Thrown when an order asks for more units than are in stock. */
public class InsufficientStockException extends RuntimeException {
    public InsufficientStockException(String message) {
        super(message);
    }
}
