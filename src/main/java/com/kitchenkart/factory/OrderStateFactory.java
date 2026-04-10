package com.kitchenkart.factory;

import com.kitchenkart.model.OrderStatus;
import com.kitchenkart.state.*;
import org.springframework.stereotype.Component;

/**
 * CREATIONAL PATTERN - Factory
 * Centralizes creation of the correct OrderState handler.
 */
@Component
public class OrderStateFactory {

    public OrderState createState(OrderStatus currentStatus) {
        switch (currentStatus) {
            case CREATED:
                return new CreatedState();
            case PAID:
                return new PaidState();
            case ACCEPTED:
            case PREPARING:
                return new PreparingState();
            case READY_FOR_DELIVERY:
            case OUT_FOR_DELIVERY:
            case DELIVERED:
                return new DeliveredState();
            case CANCELLED:
                return new CancelledState();
            default:
                throw new IllegalStateException("No state handler for status: " + currentStatus);
        }
    }
}