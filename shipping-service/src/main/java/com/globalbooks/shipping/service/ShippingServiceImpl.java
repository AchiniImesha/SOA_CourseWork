package com.globalbooks.shipping.service;

import com.globalbooks.shipping.dto.CreateShipmentRequest;
import com.globalbooks.shipping.dto.ShipmentResponse;
import com.globalbooks.shipping.entity.Carrier;
import com.globalbooks.shipping.entity.Shipment;
import com.globalbooks.shipping.entity.ShipmentStatus;
import com.globalbooks.shipping.repository.ShipmentRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * ShippingServiceImpl - Implementation of the ShippingService interface
 * 
 * This service provides business logic for shipping operations including
 * shipment creation, tracking, status updates, and cost calculations.
 * 
 * @author GlobalBooks Development Team
 * @version 1.0.0
 * @since 2025-08-10
 */
@Service
@Transactional
public class ShippingServiceImpl implements ShippingService {
    
    private final ShipmentRepository shipmentRepository;
    
    @Autowired
    public ShippingServiceImpl(ShipmentRepository shipmentRepository) {
        this.shipmentRepository = shipmentRepository;
    }
    
    @Override
    public ShipmentResponse createShipment(CreateShipmentRequest request) {
        // Validate carrier
        Carrier carrier = Carrier.valueOf(request.getCarrier().toUpperCase());
        
        // Generate tracking number
        String trackingNumber = generateTrackingNumber(carrier);
        
        // Calculate shipping cost
        BigDecimal shippingCost = BigDecimal.valueOf(calculateShippingCost(
            request.getWeightKg().doubleValue(),
            request.getOriginAddress(),
            request.getDestinationAddress(),
            request.getCarrier()
        ));
        
        // Create shipment entity
        Shipment shipment = new Shipment();
        shipment.setOrderId(request.getOrderId());
        shipment.setCustomerId(request.getCustomerId());
        shipment.setTrackingNumber(trackingNumber);
        shipment.setStatus(ShipmentStatus.CREATED);
        shipment.setCarrier(carrier);
        shipment.setOriginAddress(request.getOriginAddress());
        shipment.setDestinationAddress(request.getDestinationAddress());
        shipment.setWeightKg(request.getWeightKg());
        shipment.setDimensions(request.getDimensions());
        shipment.setShippingCost(shippingCost);
        shipment.setNotes(request.getNotes());
        shipment.setInsuranceAmount(request.getInsuranceAmount());
        shipment.setSignatureRequired(request.getSignatureRequired());
        
        // Set estimated delivery date (3-5 business days for domestic, 7-14 for international)
        LocalDateTime estimatedDelivery = calculateEstimatedDelivery(request.getDestinationAddress(), carrier);
        shipment.setEstimatedDeliveryDate(estimatedDelivery);
        
        // Save shipment
        Shipment savedShipment = shipmentRepository.save(shipment);
        
        // Convert to response DTO
        return convertToResponse(savedShipment);
    }
    
    @Override
    public ShipmentResponse getShipmentById(Long id) {
        Optional<Shipment> shipment = shipmentRepository.findById(id);
        if (shipment.isPresent()) {
            return convertToResponse(shipment.get());
        }
        throw new RuntimeException("Shipment not found with ID: " + id);
    }
    
    @Override
    public ShipmentResponse getShipmentByTrackingNumber(String trackingNumber) {
        Optional<Shipment> shipment = shipmentRepository.findByTrackingNumber(trackingNumber);
        if (shipment.isPresent()) {
            return convertToResponse(shipment.get());
        }
        throw new RuntimeException("Shipment not found with tracking number: " + trackingNumber);
    }
    
    @Override
    public List<ShipmentResponse> getShipmentsByOrderId(String orderId) {
        List<Shipment> shipments = shipmentRepository.findByOrderId(orderId);
        return shipments.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<ShipmentResponse> getShipmentsByCustomerId(String customerId) {
        List<Shipment> shipments = shipmentRepository.findByCustomerId(customerId);
        return shipments.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<ShipmentResponse> getShipmentsByStatus(ShipmentStatus status) {
        List<Shipment> shipments = shipmentRepository.findByStatus(status);
        return shipments.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }
    
    @Override
    public ShipmentResponse updateShipmentStatus(Long id, ShipmentStatus status) {
        Optional<Shipment> shipmentOpt = shipmentRepository.findById(id);
        if (shipmentOpt.isPresent()) {
            Shipment shipment = shipmentOpt.get();
            
            // Validate status transition
            if (!isValidStatusTransition(shipment.getStatus(), status)) {
                throw new RuntimeException("Invalid status transition from " + shipment.getStatus() + " to " + status);
            }
            
            shipment.setStatus(status);
            
            // Set actual delivery date if delivered
            if (status == ShipmentStatus.DELIVERED) {
                shipment.setActualDeliveryDate(LocalDateTime.now());
            }
            
            Shipment updatedShipment = shipmentRepository.save(shipment);
            return convertToResponse(updatedShipment);
        }
        throw new RuntimeException("Shipment not found with ID: " + id);
    }
    
    @Override
    public ShipmentResponse updateTrackingInfo(Long id, String trackingNumber, String carrierTrackingUrl) {
        Optional<Shipment> shipmentOpt = shipmentRepository.findById(id);
        if (shipmentOpt.isPresent()) {
            Shipment shipment = shipmentOpt.get();
            shipment.setTrackingNumber(trackingNumber);
            shipment.setCarrierTrackingUrl(carrierTrackingUrl);
            
            Shipment updatedShipment = shipmentRepository.save(shipment);
            return convertToResponse(updatedShipment);
        }
        throw new RuntimeException("Shipment not found with ID: " + id);
    }
    
    @Override
    public Double calculateShippingCost(Double weightKg, String originAddress, String destinationAddress, String carrier) {
        // Base cost
        double baseCost = 5.00;
        
        // Weight-based cost
        double weightCost = weightKg * 2.50;
        
        // Distance-based cost (simplified calculation)
        double distanceCost = calculateDistanceCost(originAddress, destinationAddress) * 0.15;
        
        // Carrier multiplier
        double carrierMultiplier = getCarrierMultiplier(carrier);
        
        double totalCost = (baseCost + weightCost + distanceCost) * carrierMultiplier;
        
        // Round to 2 decimal places
        return Math.round(totalCost * 100.0) / 100.0;
    }
    
    @Override
    public List<String> getAvailableCarriers(String region) {
        String finalRegion = (region == null || region.isEmpty()) ? "US" : region;
        
        return java.util.Arrays.stream(Carrier.values())
                .filter(carrier -> carrier.isAvailableInRegion(finalRegion))
                .map(Carrier::getCode)
                .collect(Collectors.toList());
    }
    
    @Override
    public ShipmentResponse cancelShipment(Long id) {
        Optional<Shipment> shipmentOpt = shipmentRepository.findById(id);
        if (shipmentOpt.isPresent()) {
            Shipment shipment = shipmentOpt.get();
            
            if (!shipment.getStatus().canBeCancelled()) {
                throw new RuntimeException("Shipment cannot be cancelled in current status: " + shipment.getStatus());
            }
            
            shipment.setStatus(ShipmentStatus.CANCELLED);
            Shipment cancelledShipment = shipmentRepository.save(shipment);
            return convertToResponse(cancelledShipment);
        }
        throw new RuntimeException("Shipment not found with ID: " + id);
    }
    
    @Override
    public List<String> getShipmentHistory(Long id) {
        // This would typically query a separate shipment history table
        // For now, return a simple list
        return List.of(
            "Shipment created",
            "Label generated",
            "Picked up by carrier",
            "In transit",
            "Out for delivery"
        );
    }
    
    // Helper methods
    
    private String generateTrackingNumber(Carrier carrier) {
        String prefix = carrier.getCode();
        String timestamp = String.valueOf(System.currentTimeMillis());
        String random = UUID.randomUUID().toString().substring(0, 8);
        return prefix + timestamp.substring(timestamp.length() - 6) + random.toUpperCase();
    }
    
    private LocalDateTime calculateEstimatedDelivery(String destinationAddress, Carrier carrier) {
        // Simplified calculation - in real implementation, this would use geocoding and routing APIs
        LocalDateTime now = LocalDateTime.now();
        
        if (destinationAddress.contains("US") || destinationAddress.contains("United States")) {
            return now.plusDays(3); // Domestic: 3 business days
        } else if (carrier.isInternational()) {
            return now.plusDays(10); // International: 10 business days
        } else {
            return now.plusDays(5); // Default: 5 business days
        }
    }
    
    private boolean isValidStatusTransition(ShipmentStatus currentStatus, ShipmentStatus newStatus) {
        // Define valid status transitions
        switch (currentStatus) {
            case CREATED:
                return newStatus == ShipmentStatus.PREPARING || newStatus == ShipmentStatus.CANCELLED;
            case PREPARING:
                return newStatus == ShipmentStatus.PICKED_UP || newStatus == ShipmentStatus.CANCELLED;
            case PICKED_UP:
                return newStatus == ShipmentStatus.IN_TRANSIT || newStatus == ShipmentStatus.ON_HOLD;
            case IN_TRANSIT:
                return newStatus == ShipmentStatus.OUT_FOR_DELIVERY || newStatus == ShipmentStatus.ON_HOLD;
            case OUT_FOR_DELIVERY:
                return newStatus == ShipmentStatus.DELIVERED || newStatus == ShipmentStatus.DELIVERY_ATTEMPTED;
            case DELIVERY_ATTEMPTED:
                return newStatus == ShipmentStatus.OUT_FOR_DELIVERY || newStatus == ShipmentStatus.RETURNING;
            case ON_HOLD:
                return newStatus == ShipmentStatus.IN_TRANSIT || newStatus == ShipmentStatus.RETURNING;
            default:
                return false;
        }
    }
    
    private double calculateDistanceCost(String originAddress, String destinationAddress) {
        // Simplified distance calculation - in real implementation, use geocoding APIs
        // For now, return a random distance between 100-2000 miles
        return 100 + Math.random() * 1900;
    }
    
    private double getCarrierMultiplier(String carrier) {
        // Carrier-specific pricing multipliers
        switch (carrier.toUpperCase()) {
            case "FEDEX":
                return 1.2;
            case "UPS":
                return 1.15;
            case "DHL":
                return 1.3;
            case "USPS":
                return 1.0;
            default:
                return 1.1;
        }
    }
    
    private ShipmentResponse convertToResponse(Shipment shipment) {
        ShipmentResponse response = new ShipmentResponse();
        response.setId(shipment.getId());
        response.setOrderId(shipment.getOrderId());
        response.setCustomerId(shipment.getCustomerId());
        response.setTrackingNumber(shipment.getTrackingNumber());
        response.setStatus(shipment.getStatus());
        response.setCarrier(shipment.getCarrier());
        response.setOriginAddress(shipment.getOriginAddress());
        response.setDestinationAddress(shipment.getDestinationAddress());
        response.setWeightKg(shipment.getWeightKg());
        response.setDimensions(shipment.getDimensions());
        response.setShippingCost(shipment.getShippingCost());
        response.setEstimatedDeliveryDate(shipment.getEstimatedDeliveryDate());
        response.setActualDeliveryDate(shipment.getActualDeliveryDate());
        response.setCreatedAt(shipment.getCreatedAt());
        response.setUpdatedAt(shipment.getUpdatedAt());
        response.setNotes(shipment.getNotes());
        response.setCarrierTrackingUrl(shipment.getCarrierTrackingUrl());
        response.setInsuranceAmount(shipment.getInsuranceAmount());
        response.setSignatureRequired(shipment.getSignatureRequired());
        response.setStatusDescription(shipment.getStatus().getDescription());
        response.setCarrierName(shipment.getCarrier().getFullName());
        
        return response;
    }
} 