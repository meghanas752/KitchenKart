package com.kitchenkart.controller;

import com.kitchenkart.model.Cart;
import com.kitchenkart.model.Order;
import com.kitchenkart.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * MVC Controller for Cart Management.
 *
 * MVC Role: Controller
 *   - Handles cart-related HTTP requests.
 *   - Delegates all logic to CartService.
 *   - Returns Thymeleaf view names or redirects.
 *
 * URL Mappings:
 *   GET  /cart/{customerId}                  → View cart
 *   POST /cart/{customerId}/add              → Add item to cart
 *   POST /cart/item/{cartItemId}/update      → Update item quantity
 *   POST /cart/item/{cartItemId}/remove      → Remove item from cart
 *   POST /cart/{customerId}/checkout         → Checkout (create order)
 */
@Controller
@RequestMapping("/cart")
public class CartController {

    @Autowired
    private CartService cartService;

    /**
     * Displays the cart for a customer.
     * URL: GET /cart/{customerId}
     * View: cart/cart.html
     */
    @GetMapping("/{customerId}")
    public String viewCart(@PathVariable Long customerId, Model model) {
        Cart cart = cartService.getCartByCustomerId(customerId)
                .orElse(null);

        model.addAttribute("cart", cart);
        model.addAttribute("customerId", customerId);

        // If cart exists, calculate total for display
        if (cart != null) {
            model.addAttribute("cartTotal", cart.getTotal());
        } else {
            model.addAttribute("cartTotal", 0.0);
        }

        return "cart/cart"; // maps to templates/cart/cart.html
    }

    /**
     * Adds an item to the cart.
     * URL: POST /cart/{customerId}/add
     *
     * Receives form data: menuItemId, menuItemName, unitPrice, quantity, restaurantId
     * Redirects back to cart view.
     */
    @PostMapping("/{customerId}/add")
    public String addItemToCart(@PathVariable Long customerId,
                                 @RequestParam Long menuItemId,
                                 @RequestParam String menuItemName,
                                 @RequestParam Double unitPrice,
                                 @RequestParam Integer quantity,
                                 @RequestParam Long restaurantId,
                                 RedirectAttributes redirectAttributes) {
        try {
            cartService.addItemToCart(customerId, restaurantId,
                    menuItemId, menuItemName, unitPrice, quantity);
            redirectAttributes.addFlashAttribute("successMessage",
                    menuItemName + " added to cart!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/cart/" + customerId;
    }

    /**
     * Updates the quantity of a cart item.
     * URL: POST /cart/item/{cartItemId}/update
     */
    @PostMapping("/item/{cartItemId}/update")
    public String updateItemQuantity(@PathVariable Long cartItemId,
                                      @RequestParam Integer quantity,
                                      @RequestParam Long customerId,
                                      RedirectAttributes redirectAttributes) {
        try {
            cartService.updateItemQuantity(cartItemId, quantity);
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/cart/" + customerId;
    }

    /**
     * Removes an item from the cart entirely.
     * URL: POST /cart/item/{cartItemId}/remove
     */
    @PostMapping("/item/{cartItemId}/remove")
    public String removeItem(@PathVariable Long cartItemId,
                              @RequestParam Long customerId,
                              RedirectAttributes redirectAttributes) {
        try {
            cartService.removeItemFromCart(cartItemId);
            redirectAttributes.addFlashAttribute("successMessage", "Item removed from cart.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/cart/" + customerId;
    }

    /**
     * Checkout - converts cart into a placed order.
     * URL: POST /cart/{customerId}/checkout
     *
     * On success: redirects to the new order's detail page.
     * On failure: redirects back to cart with error message.
     */
    @PostMapping("/{customerId}/checkout")
    public String checkout(@PathVariable Long customerId,
                            RedirectAttributes redirectAttributes) {
        try {
            Order order = cartService.checkout(customerId);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Order placed successfully! Order ID: " + order.getOrderId());
            return "redirect:/orders/detail/" + order.getOrderId();
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/cart/" + customerId;
        }
    }
}
