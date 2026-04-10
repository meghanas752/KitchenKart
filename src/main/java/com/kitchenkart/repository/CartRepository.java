package com.kitchenkart.repository;

import com.kitchenkart.model.Cart;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository for Cart entity.
 */
@Repository
public interface CartRepository extends JpaRepository<Cart, Long> {

    // Find the active cart for a customer
    Optional<Cart> findByCustomerId(Long customerId);

    // Find cart for a specific customer and restaurant
    Optional<Cart> findByCustomerIdAndRestaurantId(Long customerId, Long restaurantId);
}
