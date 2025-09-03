package com.globalbooks.orders.entity;

/**
 * OrderStatus Enum
 * 
 * Represents the possible statuses of an order
 * 
 * @author GlobalBooks Inc.
 * @version 1.0
 */
public enum OrderStatus {
    
    PENDING("Pending", "Order has been created but not yet processed"),
    CONFIRMED("Confirmed", "Order has been confirmed and is being processed"),
    PROCESSING("Processing", "Order is being prepared for shipping"),
    SHIPPED("Shipped", "Order has been shipped to the customer"),
    DELIVERED("Delivered", "Order has been delivered to the customer"),
    CANCELLED("Cancelled", "Order has been cancelled"),
    REFUNDED("Refunded", "Order has been refunded"),
    ON_HOLD("On Hold", "Order is temporarily on hold"),
    BACKORDERED("Backordered", "Order items are not currently in stock");

    private final String displayName;
    private final String description;

    OrderStatus(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }

    @Override
    public String toString() {
        return displayName;
    }
} 