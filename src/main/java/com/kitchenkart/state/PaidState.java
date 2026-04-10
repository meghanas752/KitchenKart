package com.kitchenkart.state;

import com.kitchenkart.model.Order;
import com.kitchenkart.model.OrderStatus;

/**
 * STATE PATTERN - Concrete State: PAID
 *
 * When an order is PAID, it can only move to:
 *   - ACCEPTED  (restaurant accepts the order)
 *   - CANCELLED (before restaurant accepts)
 */
public class PaidState implements OrderState {

    @Override
    public void handle(Order order, OrderStatus newStatus) {
        if (newStatus == OrderStatus.ACCEPTED || newStatus == OrderStatus.CANCELLED) {
            order.updateStatus(newStatus);
        } else {
            throw new IllegalStateException(
                "Cannot move from PAID to " + newStatus + ". Allowed: ACCEPTED, CANCELLED.");
        }
    }
}
