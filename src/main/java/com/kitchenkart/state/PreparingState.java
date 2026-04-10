package com.kitchenkart.state;

import com.kitchenkart.model.Order;
import com.kitchenkart.model.OrderStatus;

/**
 * STATE PATTERN - Concrete State: ACCEPTED / PREPARING
 *
 * When an order is ACCEPTED, it moves to PREPARING.
 * When PREPARING, it moves to READY_FOR_DELIVERY.
 */
public class PreparingState implements OrderState {

    @Override
    public void handle(Order order, OrderStatus newStatus) {
        OrderStatus current = order.getStatus();

        if (current == OrderStatus.ACCEPTED && newStatus == OrderStatus.PREPARING) {
            order.updateStatus(newStatus);
        } else if (current == OrderStatus.PREPARING && newStatus == OrderStatus.READY_FOR_DELIVERY) {
            order.updateStatus(newStatus);
        } else {
            throw new IllegalStateException(
                "Cannot move from " + current + " to " + newStatus);
        }
    }
}
