package com.globalbooks.shipping.service;

import com.globalbooks.shipping.dto.CreateShipmentRequest;
import com.globalbooks.shipping.dto.ShipmentResponse;
import com.globalbooks.shipping.entity.ShipmentStatus;

import java.util.List;

/**
 * ShippingService Interface - Defines the contract for shipping operations
 * 
 * This interface provides methods for managing shipments, tracking,
 * and carrier integration in the GlobalBooks shipping system.
 * 
 * @author GlobalBooks Development Team
 * @version 1.0.0
 * @since 2025-08-10
 */
public interface ShippingService {
    
    /**
     * Create a new shipment
     * @param request the shipment creation request
     * @return the created shipment response
     */
    ShipmentResponse createShipment(CreateShipmentRequest request);
    
    /**
     * Get shipment by ID
     * @param id the shipment ID
     * @return the shipment response
     */
    ShipmentResponse getShipmentById(Long id);
    
    /**
     * Get shipment by tracking number
     * @param trackingNumber the tracking number
     * @return the shipment response
     */
    ShipmentResponse getShipmentByTrackingNumber(String trackingNumber);
    
    /**
     * Get shipments by order ID
     * @param orderId the order ID
     * @return list of shipment responses
     */
    List<ShipmentResponse> getShipmentsByOrderId(String orderId);
    
    /**
     * Get shipments by customer ID
     * @param customerId the customer ID
     * @return list of shipment responses
     */
    List<ShipmentResponse> getShipmentsByCustomerId(String customerId);
    
    /**
     * Get shipments by status
     * @param status the shipment status
     * @return list of shipment responses
     */
    List<ShipmentResponse> getShipmentsByStatus(ShipmentStatus status);
    
    /**
     * Update shipment status
     * @param id the shipment ID
     * @param status the new status
     * @return the updated shipment response
     */
    ShipmentResponse updateShipmentStatus(Long id, ShipmentStatus status);
    
    /**
     * Update shipment tracking information
     * @param id the shipment ID
     * @param trackingNumber the new tracking number
     * @param carrierTrackingUrl the carrier tracking URL
     * @return the updated shipment response
     */
    ShipmentResponse updateTrackingInfo(Long id, String trackingNumber, String carrierTrackingUrl);
    
    /**
     * Calculate shipping cost
     * @param weightKg the weight in kilograms
     * @param originAddress the origin address
     * @param destinationAddress the destination address
     * @param carrier the carrier code
     * @return the calculated shipping cost
     */
    Double calculateShippingCost(Double weightKg, String originAddress, String destinationAddress, String carrier);
    
    /**
     * Get available carriers for a region
     * @param region the region code
     * @return list of available carriers
     */
    List<String> getAvailableCarriers(String region);
    
    /**
     * Cancel shipment
     * @param id the shipment ID
     * @return the cancelled shipment response
     */
    ShipmentResponse cancelShipment(Long id);
    
    /**
     * Get shipment history
     * @param id the shipment ID
     * @return list of status updates
     */
    List<String> getShipmentHistory(Long id);
} 