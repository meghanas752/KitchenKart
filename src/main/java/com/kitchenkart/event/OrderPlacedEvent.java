package com.kitchenkart.event;

import org.springframework.context.ApplicationEvent;
import java.util.Map;

public class OrderPlacedEvent extends ApplicationEvent {
    
    // A map of MenuItem IDs to the Quantity ordered
    private final Map<Long, Integer> orderedItems;

    public OrderPlacedEvent(Object source, Map<Long, Integer> orderedItems) {
        super(source);
        this.orderedItems = orderedItems;
    }

    public Map<Long, Integer> getOrderedItems() {
        return orderedItems;
    }
}