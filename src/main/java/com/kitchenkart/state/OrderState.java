package com.kitchenkart.state;

import com.kitchenkart.model.Order;
import com.kitchenkart.model.OrderStatus;

/**
 * STATE PATTERN - Interface
 *
 * Design Pattern: State (Behavioral)
 *
 * Why we use it:
 * An Order moves through many statuses: CREATED → PAID → ACCEPTED → PREPARING
 * → READY_FOR_DELIVERY → OUT_FOR_DELIVERY → DELIVERED.
 * Without this pattern, we'd have a massive if-else chain in OrderService.
 * With this pattern, each state knows ONLY its own valid transitions.
 *
 * How it works:
 * - OrderState is the interface (the contract).
 * - Each concrete class (CreatedState, PreparingState, etc.) implements this.
 * - OrderService picks the correct state object and calls handle().
 */
public interface OrderState {

    /**
     * Handles the transition to the next status.
     * Each concrete state decides if the transition is valid.
     *
     * @param order     the Order object being transitioned
     * @param newStatus the desired next status
     */
    void handle(Order order, OrderStatus newStatus);
}
