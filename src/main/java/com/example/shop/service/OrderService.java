package com.example.shop.service;

import java.util.List;

import com.example.shop.dto.CartItem;
import com.example.shop.entity.Order;

public interface OrderService {
    
    Order createOrder(List<CartItem> cartItems,
        String customerName,
        String phone,
        String address);

    Order getOrderById(Long orderId);
    
    List<Order> getAllOrders();
}
