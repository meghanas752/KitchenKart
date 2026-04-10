package com.kitchenkart.state;

import com.kitchenkart.model.Order;
import com.kitchenkart.model.OrderStatus;

/**
 * STATE PATTERN - Concrete State: OUT_FOR_DELIVERY / DELIVERED
 *
 * When READY_FOR_DELIVERY → moves to OUT_FOR_DELIVERY.
 * When OUT_FOR_DELIVERY   → moves to DELIVERED.
 * DELIVERED is a terminal state - no further transitions allowed.
 */
public class DeliveredState implements OrderState {

    @Override
    public void handle(Order order, OrderStatus newStatus) {
        OrderStatus current = order.getStatus();

        if (current == OrderStatus.READY_FOR_DELIVERY && newStatus == OrderStatus.OUT_FOR_DELIVERY) {
            order.updateStatus(newStatus);
        } else if (current == OrderStatus.OUT_FOR_DELIVERY && newStatus == OrderStatus.DELIVERED) {
            order.updateStatus(newStatus);
        } else if (current == OrderStatus.DELIVERED) {
            throw new IllegalStateException("Order is already DELIVERED. No further transitions.");
        } else {
            throw new IllegalStateException(
                "Cannot move from " + current + " to " + newStatus);
        }
    }
}
