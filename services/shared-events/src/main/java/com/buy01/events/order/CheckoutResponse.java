package com.buy01.events.order;

import org.bson.types.Decimal128;
import lombok.Builder;
import org.bson.types.Decimal128;

@Builder 
public record CheckoutResponse(
    String id,
    Decimal128 currentPrice,
    Decimal128 oldPrice,
    Decimal128 difference,
    int requestedQuantity,
    int availableQuantity,
    ProductCheckoutStatus status
) {

    public CheckoutResponse withStatus(ProductCheckoutStatus newStatus) {
        return new CheckoutResponse(id, currentPrice, oldPrice, difference,
                requestedQuantity, availableQuantity, newStatus);
    }

    public CheckoutResponse withAvailableQuantity(int newQuantity) {
        return new CheckoutResponse(id, currentPrice, oldPrice, difference,
                requestedQuantity, newQuantity, status);
    }
}

