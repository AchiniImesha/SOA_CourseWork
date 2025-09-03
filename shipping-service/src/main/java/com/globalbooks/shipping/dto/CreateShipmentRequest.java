package com.globalbooks.shipping.dto;

import java.math.BigDecimal;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import javax.validation.constraints.Size;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * CreateShipmentRequest DTO - Request payload for creating a new shipment
 * 
 * This DTO contains all the necessary information required to create
 * a new shipment in the GlobalBooks shipping system.
 * 
 * @author GlobalBooks Development Team
 * @version 1.0.0
 * @since 2025-08-10
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateShipmentRequest {
    
    @NotBlank(message = "Order ID is required")
    @Size(max = 50, message = "Order ID must not exceed 50 characters")
    private String orderId;
    
    @NotBlank(message = "Customer ID is required")
    @Size(max = 50, message = "Customer ID must not exceed 50 characters")
    private String customerId;
    
    @NotBlank(message = "Origin address is required")
    @Size(max = 500, message = "Origin address must not exceed 500 characters")
    private String originAddress;
    
    @NotBlank(message = "Destination address is required")
    @Size(max = 500, message = "Destination address must not exceed 500 characters")
    private String destinationAddress;
    
    @NotNull(message = "Weight is required")
    @Positive(message = "Weight must be positive")
    private BigDecimal weightKg;
    
    @NotBlank(message = "Dimensions are required")
    @Size(max = 50, message = "Dimensions must not exceed 50 characters")
    private String dimensions; // Format: "LxWxH in cm"
    
    @NotBlank(message = "Carrier is required")
    private String carrier; // Will be converted to Carrier enum
    
    @Size(max = 1000, message = "Notes must not exceed 1000 characters")
    private String notes;
    
    private BigDecimal insuranceAmount;
    
    private Boolean signatureRequired = false;
    
    private String preferredDeliveryDate; // ISO 8601 format
    
    private String specialInstructions; // Fragile, handle with care, etc.
    
    // Manual getters and setters to ensure compilation works
    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }
    
    public String getCustomerId() { return customerId; }
    public void setCustomerId(String customerId) { this.customerId = customerId; }
    
    public String getOriginAddress() { return originAddress; }
    public void setOriginAddress(String originAddress) { this.originAddress = originAddress; }
    
    public String getDestinationAddress() { return destinationAddress; }
    public void setDestinationAddress(String destinationAddress) { this.destinationAddress = destinationAddress; }
    
    public BigDecimal getWeightKg() { return weightKg; }
    public void setWeightKg(BigDecimal weightKg) { this.weightKg = weightKg; }
    
    public String getDimensions() { return dimensions; }
    public void setDimensions(String dimensions) { this.dimensions = dimensions; }
    
    public String getCarrier() { return carrier; }
    public void setCarrier(String carrier) { this.carrier = carrier; }
    
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    
    public BigDecimal getInsuranceAmount() { return insuranceAmount; }
    public void setInsuranceAmount(BigDecimal insuranceAmount) { this.insuranceAmount = insuranceAmount; }
    
    public Boolean getSignatureRequired() { return signatureRequired; }
    public void setSignatureRequired(Boolean signatureRequired) { this.signatureRequired = signatureRequired; }
    
    public String getPreferredDeliveryDate() { return preferredDeliveryDate; }
    public void setPreferredDeliveryDate(String preferredDeliveryDate) { this.preferredDeliveryDate = preferredDeliveryDate; }
    
    public String getSpecialInstructions() { return specialInstructions; }
    public void setSpecialInstructions(String specialInstructions) { this.specialInstructions = specialInstructions; }
} 