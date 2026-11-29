package com.buy01.events.exception;

import java.lang.RuntimeException;
import java.util.List;
import com.buy01.events.order.CheckoutResponse;


public class OutOfStockException extends RuntimeException {
    private final List<CheckoutResponse> items;

    public OutOfStockException(List<CheckoutResponse> items) {
        super("Some products are out of stock");
        this.items = items;
    }

    public List<CheckoutResponse> getItems() { return items; }
}