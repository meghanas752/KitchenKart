package com.kitchenkart.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a customer's shopping cart before checkout.
 * Composition: Cart contains CartItems (orphanRemoval = true).
 * One active cart per customer at a time.
 *
 * Design Principle: SRP - Cart only manages its own items and total calculation.
 */
@Entity
@Table(name = "carts")
public class Cart {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long cartId;

    private Long customerId;
    private Long restaurantId; // Cart is tied to one restaurant at a time

    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "cart", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CartItem> cartItems = new ArrayList<>();

    public Cart() {}

    public Cart(Long customerId, Long restaurantId) {
        this.customerId = customerId;
        this.restaurantId = restaurantId;
        this.createdAt = LocalDateTime.now();
    }

    /**
     * Calculates the total price of all items in the cart.
     * Iterates over all CartItems and sums their subTotal().
     */
    public Double getTotal() {
        return cartItems.stream()
                .mapToDouble(CartItem::subTotal)
                .sum();
    }

    /**
     * Removes all items from the cart.
     * Called after a successful checkout / order placement.
     */
    public void clear() {
        this.cartItems.clear();
    }

    // --- Getters and Setters ---

    public Long getCartId() { return cartId; }
    public void setCartId(Long cartId) { this.cartId = cartId; }

    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }

    public Long getRestaurantId() { return restaurantId; }
    public void setRestaurantId(Long restaurantId) { this.restaurantId = restaurantId; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public List<CartItem> getCartItems() { return cartItems; }
    public void setCartItems(List<CartItem> cartItems) { this.cartItems = cartItems; }
}
