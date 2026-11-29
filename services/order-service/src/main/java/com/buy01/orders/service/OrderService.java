package com.buy01.orders.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.bson.types.Decimal128;
import org.springframework.stereotype.Service;
import com.buy01.orders.client.ProductClient;
import com.buy01.orders.common.Product;
import com.buy01.orders.exception.CartNotFoundException;
import com.buy01.orders.exception.EmptyCartException;
import com.buy01.events.order.CheckoutResponse;
import com.buy01.events.order.ProductCheckoutStatus;
import com.buy01.events.exception.OutOfStockException;
import com.buy01.orders.model.dto.ProductResponse;
import com.buy01.orders.model.entity.Cart;
import lombok.AllArgsConstructor;
import lombok.Data;

@AllArgsConstructor
@Data 
@Service 
public class OrderService {
    private final CartService cartService;
    private final ProductClient productClient;

    public void processOrder(String username) {
        Cart cart = this.cartService.loadAndModifyCart(username);
        validateCart(cart);
        List<String> ids =  cart.getItems()
                                .stream()
                                .map(Product::getId)
                                .toList();
        List<ProductResponse> avilableProdutcs = this.productClient.loadProducts(ids);
        System.out.println("ids : " + ids);
        System.out.println("available products : " + avilableProdutcs);
        List<CheckoutResponse> checkoutResponseList = new ArrayList<>(cart.getItems().size());
        boolean success = true;
        for (Product product : cart.getItems()) {
            ProductResponse productResponse = avilableProdutcs.stream().filter(p -> p.getId().equals(product.getId())).findFirst().orElse(null);
            if (productResponse == null) {
                CheckoutResponse checkoutResponse = CheckoutResponse.builder()
                                                        .id(product.getId())
                                                        .oldPrice(product.getPrice())
                                                        .requestedQuantity(product.getQuantity())
                                                        .availableQuantity(0)
                                                        .status(ProductCheckoutStatus.OUT_OF_STOCK)
                                                        .build();
                checkoutResponseList.add(checkoutResponse);
                success = false;
                continue;
            }

            if (product.getPrice().bigDecimalValue().compareTo(productResponse.getPrice().bigDecimalValue()) < 0 ) {
                // product in cart has price up
                CheckoutResponse checkoutResponse = CheckoutResponse.builder()
                                                        .id(product.getId())
                                                        .oldPrice(product.getPrice())
                                                        .requestedQuantity(product.getQuantity())
                                                        .availableQuantity(productResponse.getQuantity())
                                                        .currentPrice(productResponse.getPrice())
                                                        .difference(new Decimal128(productResponse.getPrice().bigDecimalValue().subtract(product.getPrice().bigDecimalValue())))
                                                        .status(ProductCheckoutStatus.PRICE_UP)
                                                        .build();
                checkoutResponseList.add(checkoutResponse);
                success = false;
                continue;
            }

            CheckoutResponse checkoutResponse = CheckoutResponse.builder()
                                                        .id(product.getId())
                                                        .oldPrice(product.getPrice())
                                                        .requestedQuantity(product.getQuantity())
                                                        .availableQuantity(productResponse.getQuantity())
                                                        .currentPrice(productResponse.getPrice())
                                                        .difference(new Decimal128(productResponse.getPrice().bigDecimalValue().subtract(product.getPrice().bigDecimalValue())))
                                                        .status(ProductCheckoutStatus.AVAILABLE)
                                                        .build();
            checkoutResponseList.add(checkoutResponse);
            
        }
        if(!success) {
            throw new OutOfStockException(checkoutResponseList);
        }
        this.productClient.reserve(checkoutResponseList);
    }

    private void validateCart(Cart cart) {
        if (cart == null) {
            throw new CartNotFoundException("cart not available");
        }
        
        if (cart.getItems().isEmpty()) {
            this.cartService.releaseCart(cart.getUsername());
            throw new EmptyCartException("can not place order with empty cart!");
        }
    }
    

}
