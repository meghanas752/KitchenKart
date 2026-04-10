package com.kitchenkart.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a customer order.
 * Uses the State Pattern (via OrderState interface) to manage valid status transitions.
 * Design Principle applied: Single Responsibility - Order only holds order data + lifecycle logic.
 *
 * Creational Pattern used here: Builder Pattern
 * - Helps construct an Order step by step, especially when it contains multiple OrderItems.
 */
@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long orderId;

    private LocalDateTime orderTime;

    @Enumerated(EnumType.STRING)
    private OrderStatus status;

    private Double totalAmount;

    // Foreign keys to Customer and Restaurant (kept as IDs for module independence)
    private Long customerId;
    private Long restaurantId;

    private String cancelReason;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> orderItems = new ArrayList<>();

    // Default constructor required by JPA
    public Order() {}

    public Order(Long customerId, Long restaurantId) {
        this.customerId = customerId;
        this.restaurantId = restaurantId;
        this.orderTime = LocalDateTime.now();
        this.status = OrderStatus.CREATED;
        this.totalAmount = 0.0;
    }

    private Order(Builder builder) {
        this.customerId = builder.customerId;
        this.restaurantId = builder.restaurantId;
        this.orderTime = builder.orderTime != null ? builder.orderTime : LocalDateTime.now();
        this.status = builder.status != null ? builder.status : OrderStatus.CREATED;
        this.cancelReason = builder.cancelReason;
        this.orderItems = new ArrayList<>(builder.orderItems);

        for (OrderItem item : this.orderItems) {
            item.setOrder(this);
        }

        this.totalAmount = builder.totalAmount != null
                ? builder.totalAmount
                : this.orderItems.stream().mapToDouble(OrderItem::lineTotal).sum();
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long customerId;
        private Long restaurantId;
        private LocalDateTime orderTime;
        private OrderStatus status;
        private Double totalAmount;
        private String cancelReason;
        private List<OrderItem> orderItems = new ArrayList<>();

        public Builder customerId(Long customerId) {
            this.customerId = customerId;
            return this;
        }

        public Builder restaurantId(Long restaurantId) {
            this.restaurantId = restaurantId;
            return this;
        }

        public Builder orderTime(LocalDateTime orderTime) {
            this.orderTime = orderTime;
            return this;
        }

        public Builder status(OrderStatus status) {
            this.status = status;
            return this;
        }

        public Builder totalAmount(Double totalAmount) {
            this.totalAmount = totalAmount;
            return this;
        }

        public Builder cancelReason(String cancelReason) {
            this.cancelReason = cancelReason;
            return this;
        }

        public Builder addItem(OrderItem item) {
            this.orderItems.add(item);
            return this;
        }

        public Builder addItems(List<OrderItem> items) {
            this.orderItems.addAll(items);
            return this;
        }

        public Order build() {
            if (customerId == null || restaurantId == null) {
                throw new IllegalStateException("customerId and restaurantId are required");
            }
            return new Order(this);
        }
    }

    /**
     * Cancels the order if it is in a cancellable state.
     * Only CREATED or PAID orders can be cancelled.
     * Throws IllegalStateException if cancellation is not allowed.
     */
    public void cancel(String reason) {
        if (this.status == OrderStatus.CREATED || this.status == OrderStatus.PAID) {
            this.status = OrderStatus.CANCELLED;
            this.cancelReason = reason;
        } else {
            throw new IllegalStateException(
                "Cannot cancel order in current state: " + this.status);
        }
    }

    /**
     * Updates the order status.
     * Called by OrderService after State Pattern validation.
     */
    public void updateStatus(OrderStatus newStatus) {
        this.status = newStatus;
    }

    // --- Getters and Setters ---

    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }

    public LocalDateTime getOrderTime() { return orderTime; }
    public void setOrderTime(LocalDateTime orderTime) { this.orderTime = orderTime; }

    public OrderStatus getStatus() { return status; }
    public void setStatus(OrderStatus status) { this.status = status; }

    public Double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(Double totalAmount) { this.totalAmount = totalAmount; }

    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }

    public Long getRestaurantId() { return restaurantId; }
    public void setRestaurantId(Long restaurantId) { this.restaurantId = restaurantId; }

    public String getCancelReason() { return cancelReason; }
    public void setCancelReason(String cancelReason) { this.cancelReason = cancelReason; }

    public List<OrderItem> getOrderItems() { return orderItems; }
    public void setOrderItems(List<OrderItem> orderItems) { this.orderItems = orderItems; }
}