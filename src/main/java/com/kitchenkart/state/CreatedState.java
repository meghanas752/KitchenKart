package com.kitchenkart.state;

import com.kitchenkart.model.Order;
import com.kitchenkart.model.OrderStatus;

/**
 * STATE PATTERN - Concrete State: CREATED
 *
 * When an order is CREATED, it can only move to:
 *   - PAID      (customer pays)
 *   - CANCELLED (customer cancels before paying)
 */
public class CreatedState implements OrderState {

    @Override
    public void handle(Order order, OrderStatus newStatus) {
        if (newStatus == OrderStatus.PAID || newStatus == OrderStatus.CANCELLED) {
            order.updateStatus(newStatus);
        } else {
            throw new IllegalStateException(
                "Cannot move from CREATED to " + newStatus + ". Allowed: PAID, CANCELLED.");
        }
    }
}
