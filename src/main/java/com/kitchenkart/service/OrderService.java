package com.kitchenkart.service;

import com.kitchenkart.factory.OrderFactory;
import com.kitchenkart.factory.OrderStateFactory;
import com.kitchenkart.model.Order;
import com.kitchenkart.model.OrderItem;
import com.kitchenkart.model.OrderStatus;
import com.kitchenkart.repository.OrderRepository;
import com.kitchenkart.state.OrderState;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service layer for Order Management (Major Feature).
 *
 * Design Principle: Single Responsibility Principle (SRP)
 *   - This class ONLY handles order business logic.
 *   - It does NOT handle HTTP requests (that's the controller's job).
 *   - It does NOT directly touch the DB (that's the repository's job).
 *
 * Design Pattern: State Pattern
 *   - OrderStateFactory maps the current OrderStatus to the correct
 *     concrete state class, which enforces valid transitions.
 *
 * Creational Patterns used here:
 *   - Factory Pattern via OrderFactory and OrderStateFactory
 */
@Service
public class OrderService {
    @Autowired
    private org.springframework.context.ApplicationEventPublisher eventPublisher;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderFactory orderFactory;

    @Autowired
    private OrderStateFactory orderStateFactory;

    /**
     * Places a new order from a list of order items.
     * Uses OrderFactory to create a fresh Order object.
     */
    @Transactional
    public Order placeOrder(Long customerId, Long restaurantId, List<OrderItem> items) {
        Order order = orderFactory.createNewOrder(customerId, restaurantId, items);

        // Save the order to the database first AND assign it to the savedOrder variable
        Order savedOrder = orderRepository.save(order);

        // --- OBSERVER PATTERN LOGIC ---
        java.util.Map<Long, Integer> itemMap = new java.util.HashMap<>();
        for (OrderItem item : savedOrder.getOrderItems()) {
            itemMap.put(item.getMenuItemId(), item.getQuantity());
        }

        eventPublisher.publishEvent(new com.kitchenkart.event.OrderPlacedEvent(this, itemMap));
        // ----------------------------------

        return savedOrder;
    }

    /**
     * Retrieves all orders for a customer, sorted by most recent first.
     * Used for the Order History page.
     */
    public List<Order> getOrderHistory(Long customerId) {
        return orderRepository.findByCustomerIdOrderByOrderTimeDesc(customerId);
    }

    /**
     * Retrieves a single order by its ID.
     * Throws exception if order not found.
     */
    public Order getOrderById(Long orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found with ID: " + orderId));
    }

    /**
     * Cancels an order.
     * Delegates to the Order entity's cancel() method which checks valid states.
     */
    @Transactional
    public Order cancelOrder(Long orderId, String reason) {
        Order order = getOrderById(orderId);
        order.cancel(reason); // throws IllegalStateException if not cancellable
        return orderRepository.save(order);
    }

    /**
     * Updates the status of an order using the STATE PATTERN.
     *
     * How State Pattern works here:
     * 1. We look at the order's CURRENT status.
     * 2. We ask OrderStateFactory for the matching state handler.
     * 3. We call handle(order, newStatus) on that state handler.
     * 4. The state handler decides if the transition is VALID or throws an error.
     */
    @Transactional
    public Order updateOrderStatus(Long orderId, OrderStatus newStatus) {
        Order order = getOrderById(orderId);
        OrderState stateHandler = orderStateFactory.createState(order.getStatus());
        stateHandler.handle(order, newStatus);
        return orderRepository.save(order);
    }

    /**
     * Returns all orders with a given status.
     * Used by RestaurantStaff to see pending orders.
     */
    public List<Order> getOrdersByStatus(OrderStatus status) {
        return orderRepository.findByStatus(status);
    }
}