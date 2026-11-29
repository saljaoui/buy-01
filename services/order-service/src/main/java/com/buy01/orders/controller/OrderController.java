package com.buy01.orders.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.buy01.orders.model.dto.ProductResponse;
import com.buy01.orders.service.CartService;
import com.buy01.orders.service.OrderService;
import lombok.AllArgsConstructor;
import org.springframework.security.core.Authentication;

@AllArgsConstructor
@RestController
@RequestMapping("/api/order")
public class OrderController {
    private final CartService cartService;
    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<?> create(Authentication authentication) {
        this.orderService.processOrder(authentication.getName());
        return ResponseEntity.ok().body("successfuly");
    }

    

}
