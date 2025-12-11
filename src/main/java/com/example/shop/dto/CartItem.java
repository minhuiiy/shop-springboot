package com.example.shop.dto;

import java.math.BigDecimal;

import com.example.shop.entity.Product;

import lombok.Data;

@Data
public class CartItem {
    private Product product;
    private int quantity;

    public BigDecimal getTotalPrice() {
        if(product == null || product.getPrice() == null) {
            return BigDecimal.ZERO;
        }
        return product.getPrice().multiply(BigDecimal.valueOf(quantity));
    }
}
