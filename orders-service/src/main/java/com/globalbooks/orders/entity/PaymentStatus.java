package com.globalbooks.orders.entity;

/**
 * PaymentStatus Enum
 * 
 * Represents the possible payment statuses of an order
 * 
 * @author GlobalBooks Inc.
 * @version 1.0
 */
public enum PaymentStatus {
    
    PENDING("Pending", "Payment has not been processed yet"),
    AUTHORIZED("Authorized", "Payment has been authorized but not captured"),
    CAPTURED("Captured", "Payment has been captured and funds transferred"),
    FAILED("Failed", "Payment processing failed"),
    DECLINED("Declined", "Payment was declined by the payment processor"),
    REFUNDED("Refunded", "Payment has been refunded to the customer"),
    PARTIALLY_REFUNDED("Partially Refunded", "Payment has been partially refunded"),
    CANCELLED("Cancelled", "Payment has been cancelled"),
    EXPIRED("Expired", "Payment authorization has expired");

    private final String displayName;
    private final String description;

    PaymentStatus(String displayName, String description) {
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