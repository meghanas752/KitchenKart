package com.kitchenkart.repository;

import com.kitchenkart.model.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for OrderItem entity.
 */
@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    // Find all items belonging to a specific order
    List<OrderItem> findByOrder_OrderId(Long orderId);
}
