package com.globalbooks.shipping.entity;

/**
 * ShipmentStatus Enum - Defines the possible states of a shipment
 * 
 * This enum represents the complete lifecycle of a shipment from
 * creation to final delivery, following standard shipping industry
 * status conventions.
 * 
 * @author GlobalBooks Development Team
 * @version 1.0.0
 * @since 2025-08-10
 */
public enum ShipmentStatus {
    
    /**
     * Shipment has been created but not yet processed
     */
    CREATED("Created", "Shipment has been created"),
    
    /**
     * Shipment is being prepared for pickup
     */
    PREPARING("Preparing", "Shipment is being prepared for pickup"),
    
    /**
     * Shipment has been picked up by carrier
     */
    PICKED_UP("Picked Up", "Shipment has been picked up by carrier"),
    
    /**
     * Shipment is in transit to destination
     */
    IN_TRANSIT("In Transit", "Shipment is in transit to destination"),
    
    /**
     * Shipment is out for delivery
     */
    OUT_FOR_DELIVERY("Out for Delivery", "Shipment is out for delivery"),
    
    /**
     * Shipment has been delivered successfully
     */
    DELIVERED("Delivered", "Shipment has been delivered successfully"),
    
    /**
     * Delivery attempt was made but recipient was not available
     */
    DELIVERY_ATTEMPTED("Delivery Attempted", "Delivery attempt was made but recipient was not available"),
    
    /**
     * Shipment is being returned to sender
     */
    RETURNING("Returning", "Shipment is being returned to sender"),
    
    /**
     * Shipment has been returned to sender
     */
    RETURNED("Returned", "Shipment has been returned to sender"),
    
    /**
     * Shipment has been lost in transit
     */
    LOST("Lost", "Shipment has been lost in transit"),
    
    /**
     * Shipment has been damaged in transit
     */
    DAMAGED("Damaged", "Shipment has been damaged in transit"),
    
    /**
     * Shipment has been cancelled
     */
    CANCELLED("Cancelled", "Shipment has been cancelled"),
    
    /**
     * Shipment is on hold due to issues
     */
    ON_HOLD("On Hold", "Shipment is on hold due to issues");
    
    private final String displayName;
    private final String description;
    
    ShipmentStatus(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    public String getDescription() {
        return description;
    }
    
    /**
     * Check if the shipment is in a final state
     * @return true if the status is final (delivered, returned, lost, damaged, cancelled)
     */
    public boolean isFinalState() {
        return this == DELIVERED || this == RETURNED || this == LOST || 
               this == DAMAGED || this == CANCELLED;
    }
    
    /**
     * Check if the shipment is in an active state
     * @return true if the status indicates active shipping
     */
    public boolean isActive() {
        return this == PREPARING || this == PICKED_UP || this == IN_TRANSIT || 
               this == OUT_FOR_DELIVERY || this == DELIVERY_ATTEMPTED;
    }
    
    /**
     * Check if the shipment can be cancelled
     * @return true if the status allows cancellation
     */
    public boolean canBeCancelled() {
        return this == CREATED || this == PREPARING;
    }
    
    @Override
    public String toString() {
        return displayName;
    }
} 