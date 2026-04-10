package com.kitchenkart.repository;

import com.kitchenkart.model.Order;
import com.kitchenkart.model.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for Order entity.
 * Extends JpaRepository - gives us save(), findById(), findAll(), delete() for free.
 * We add custom query methods using Spring Data JPA naming conventions.
 */
@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    // Find all orders for a specific customer (for order history page)
    List<Order> findByCustomerIdOrderByOrderTimeDesc(Long customerId);

    // Find all orders with a specific status (e.g., all PREPARING orders)
    List<Order> findByStatus(OrderStatus status);

    // Find active orders for a customer (not delivered/cancelled)
    List<Order> findByCustomerIdAndStatus(Long customerId, OrderStatus status);
}
