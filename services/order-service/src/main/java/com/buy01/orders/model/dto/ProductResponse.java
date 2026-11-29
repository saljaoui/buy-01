package com.buy01.orders.model.dto;

import org.bson.types.Decimal128;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class ProductResponse {
    private String id;
    private String name;
    private Decimal128 price;
    private int quantity;
}
