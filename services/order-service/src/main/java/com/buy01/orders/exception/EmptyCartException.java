package com.buy01.orders.exception;

public class EmptyCartException extends RuntimeException {
    
    public EmptyCartException(String message) {
        super(message);
    }
}
