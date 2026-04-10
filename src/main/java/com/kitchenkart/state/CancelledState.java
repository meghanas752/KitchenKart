package com.kitchenkart.state;

import com.kitchenkart.model.Order;
import com.kitchenkart.model.OrderStatus;

/**
 * STATE PATTERN - Concrete State: CANCELLED
 *
 * CANCELLED is a terminal state.
 * A cancelled order can only move to REFUNDED (for refund processing).
 */
public class CancelledState implements OrderState {

    @Override
    public void handle(Order order, OrderStatus newStatus) {
        if (newStatus == OrderStatus.REFUNDED) {
            order.updateStatus(newStatus);
        } else {
            throw new IllegalStateException(
                "Order is CANCELLED. Only REFUNDED is allowed. Cannot move to: " + newStatus);
        }
    }
}
