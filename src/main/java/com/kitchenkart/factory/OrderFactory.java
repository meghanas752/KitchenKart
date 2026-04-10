package com.kitchenkart.factory;

import com.kitchenkart.model.Order;
import com.kitchenkart.model.OrderItem;
import com.kitchenkart.model.OrderStatus;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * CREATIONAL PATTERN - Factory
 * Builds a fresh Order object for checkout.
 */
@Component
public class OrderFactory {

    public Order createNewOrder(Long customerId, Long restaurantId, List<OrderItem> items) {
        return Order.builder()
                .customerId(customerId)
                .restaurantId(restaurantId)
                .status(OrderStatus.CREATED)
                .addItems(items)
                .build();
    }
}