package com.kitchenkart.service;

import com.kitchenkart.model.*;
import com.kitchenkart.repository.CartItemRepository;
import com.kitchenkart.repository.CartRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Service layer for Cart Management (Minor Feature).
 *
 * Design Principle: Single Responsibility Principle (SRP)
 *   - CartService ONLY manages cart lifecycle: add, update, remove, checkout.
 *   - Checkout converts the cart into an Order via OrderService.
 *
 * Design Principle: Open/Closed Principle (OCP)
 *   - Adding new cart behaviour (e.g. promo codes) can be done by extending
 *     this service without modifying existing methods.
 */
@Service
public class CartService {

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private CartItemRepository cartItemRepository;

    @Autowired
    private OrderService orderService;

    /**
     * Gets the active cart for a customer.
     * Creates a new cart if none exists.
     */
    @Transactional
    public Cart getOrCreateCart(Long customerId, Long restaurantId) {
        return cartRepository
                .findByCustomerId(customerId)
                .orElseGet(() -> {
                    Cart newCart = new Cart(customerId, restaurantId);
                    return cartRepository.save(newCart);
                });
    }

    /**
     * Adds a menu item to the cart.
     *
     * If the item already exists in the cart → increments quantity.
     * If not → creates a new CartItem and adds it.
     */
    @Transactional
    public Cart addItemToCart(Long customerId, Long restaurantId,
                               Long menuItemId, String menuItemName,
                               Double unitPrice, Integer quantity) {

        Cart cart = getOrCreateCart(customerId, restaurantId);

        // Check if item already in cart
        Optional<CartItem> existing = cartItemRepository
                .findByCart_CartIdAndMenuItemId(cart.getCartId(), menuItemId);

        if (existing.isPresent()) {
            // Item exists - just increase quantity
            CartItem item = existing.get();
            item.setQuantity(item.getQuantity() + quantity);
            cartItemRepository.save(item);
        } else {
            // New item - add to cart
            CartItem newItem = new CartItem(menuItemId, menuItemName, quantity, unitPrice);
            newItem.setCart(cart);
            cart.getCartItems().add(newItem);
            cartItemRepository.save(newItem);
        }

        return cartRepository.save(cart);
    }

    /**
     * Updates the quantity of a specific cart item.
     * If quantity is set to 0 or less, the item is removed.
     */
    @Transactional
    public Cart updateItemQuantity(Long cartItemId, Integer newQuantity) {
        CartItem item = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new RuntimeException("CartItem not found: " + cartItemId));

        if (newQuantity <= 0) {
            Cart cart = item.getCart();
            cart.getCartItems().remove(item);
            cartItemRepository.delete(item);
            return cartRepository.save(cart);
        } else {
            item.setQuantity(newQuantity);
            cartItemRepository.save(item);
            return item.getCart();
        }
    }

    /**
     * Removes a specific item from the cart entirely.
     */
    @Transactional
    public Cart removeItemFromCart(Long cartItemId) {
        CartItem item = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new RuntimeException("CartItem not found: " + cartItemId));

        Cart cart = item.getCart();
        cart.getCartItems().remove(item);
        cartItemRepository.delete(item);
        return cartRepository.save(cart);
    }

    /**
     * Retrieves the current cart for a customer.
     */
    public Optional<Cart> getCartByCustomerId(Long customerId) {
        return cartRepository.findByCustomerId(customerId);
    }

    /**
     * CHECKOUT - Converts the cart into a placed Order.
     *
     * Steps:
     * 1. Load the customer's cart.
     * 2. Convert each CartItem → OrderItem using Builder Pattern.
     * 3. Call OrderService.placeOrder() to create the Order in DB.
     * 4. Clear and delete the cart (it's no longer needed).
     *
     * Returns the newly created Order.
     */
    @Transactional
    public Order checkout(Long customerId) {
        Cart cart = cartRepository.findByCustomerId(customerId)
                .orElseThrow(() -> new RuntimeException("No cart found for customer: " + customerId));

        if (cart.getCartItems().isEmpty()) {
            throw new RuntimeException("Cannot checkout with an empty cart.");
        }

        // Convert CartItems to OrderItems using Builder Pattern
        List<OrderItem> orderItems = new ArrayList<>();
        for (CartItem cartItem : cart.getCartItems()) {
            OrderItem orderItem = OrderItem.builder()
                    .menuItemId(cartItem.getMenuItemId())
                    .menuItemName(cartItem.getMenuItemName())
                    .quantity(cartItem.getQuantity())
                    .unitPrice(cartItem.getUnitPrice())
                    .build();
            orderItems.add(orderItem);
        }

        // Place the order via OrderService
        Order order = orderService.placeOrder(cart.getCustomerId(), cart.getRestaurantId(), orderItems);

        // Clear the cart after successful order placement
        cart.clear();
        cartRepository.delete(cart);

        return order;
    }
}