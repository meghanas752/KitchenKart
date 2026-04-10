package com.kitchenkart.model;

import jakarta.persistence.*;

/**
 * Represents a single line item inside an Order.
 * Composition relationship: Order "owns" its OrderItems.
 * If an Order is deleted, its OrderItems are deleted too (orphanRemoval on Order side).
 *
 * Creational Pattern used here: Builder Pattern
 * - Makes OrderItem creation cleaner and safer when multiple fields are involved.
 */
@Entity
@Table(name = "order_items")
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long orderItemId;

    private Integer quantity;
    private Double unitPrice;

    // Snapshot of menu item details at time of order (price may change later)
    private Long menuItemId;
    private String menuItemName;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id")
    private Order order;

    public OrderItem() {}

    public OrderItem(Long menuItemId, String menuItemName, Integer quantity, Double unitPrice) {
        this.menuItemId = menuItemId;
        this.menuItemName = menuItemName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    private OrderItem(Builder builder) {
        this.menuItemId = builder.menuItemId;
        this.menuItemName = builder.menuItemName;
        this.quantity = builder.quantity;
        this.unitPrice = builder.unitPrice;
        this.order = builder.order;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long menuItemId;
        private String menuItemName;
        private Integer quantity;
        private Double unitPrice;
        private Order order;

        public Builder menuItemId(Long menuItemId) {
            this.menuItemId = menuItemId;
            return this;
        }

        public Builder menuItemName(String menuItemName) {
            this.menuItemName = menuItemName;
            return this;
        }

        public Builder quantity(Integer quantity) {
            this.quantity = quantity;
            return this;
        }

        public Builder unitPrice(Double unitPrice) {
            this.unitPrice = unitPrice;
            return this;
        }

        public Builder order(Order order) {
            this.order = order;
            return this;
        }

        public OrderItem build() {
            if (menuItemId == null || menuItemName == null || quantity == null || unitPrice == null) {
                throw new IllegalStateException("menuItemId, menuItemName, quantity and unitPrice are required");
            }
            return new OrderItem(this);
        }
    }

    /**
     * Calculates the total price for this line item.
     * lineTotal = quantity * unitPrice
     */
    public Double lineTotal() {
        return this.quantity * this.unitPrice;
    }

    // --- Getters and Setters ---

    public Long getOrderItemId() { return orderItemId; }
    public void setOrderItemId(Long orderItemId) { this.orderItemId = orderItemId; }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }

    public Double getUnitPrice() { return unitPrice; }
    public void setUnitPrice(Double unitPrice) { this.unitPrice = unitPrice; }

    public Long getMenuItemId() { return menuItemId; }
    public void setMenuItemId(Long menuItemId) { this.menuItemId = menuItemId; }

    public String getMenuItemName() { return menuItemName; }
    public void setMenuItemName(String menuItemName) { this.menuItemName = menuItemName; }

    public Order getOrder() { return order; }
    public void setOrder(Order order) { this.order = order; }
}