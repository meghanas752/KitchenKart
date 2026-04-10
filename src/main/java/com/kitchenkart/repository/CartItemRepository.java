package com.kitchenkart.repository;

import com.kitchenkart.model.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for CartItem entity.
 */
@Repository
public interface CartItemRepository extends JpaRepository<CartItem, Long> {

    // Find all items in a specific cart
    List<CartItem> findByCart_CartId(Long cartId);

    // Find a specific menu item already in a cart (to update quantity instead of duplicating)
    Optional<CartItem> findByCart_CartIdAndMenuItemId(Long cartId, Long menuItemId);
}
