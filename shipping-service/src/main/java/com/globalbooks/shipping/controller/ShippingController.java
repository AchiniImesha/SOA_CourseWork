package com.globalbooks.shipping.controller;

import com.globalbooks.shipping.dto.CreateShipmentRequest;
import com.globalbooks.shipping.dto.ShipmentResponse;
import com.globalbooks.shipping.entity.ShipmentStatus;
import com.globalbooks.shipping.service.ShippingService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * ShippingController - REST API endpoints for shipping operations
 * 
 * This controller provides RESTful endpoints for managing shipments,
 * tracking, and carrier operations in the GlobalBooks shipping system.
 * 
 * @author GlobalBooks Development Team
 * @version 1.0.0
 * @since 2025-08-10
 */
@RestController
@RequestMapping("/shipping")
@Validated
@Tag(name = "Shipping Service", description = "APIs for managing shipments and tracking")
public class ShippingController {
    
    private final ShippingService shippingService;
    
    @Autowired
    public ShippingController(ShippingService shippingService) {
        this.shippingService = shippingService;
    }
    
    /**
     * Create a new shipment
     * POST /shipping/shipments
     */
    @PostMapping("/shipments")
    @Operation(summary = "Create a new shipment", description = "Creates a new shipment with the provided details")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Shipment created successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid request data"),
        @ApiResponse(responseCode = "401", description = "Unauthorized"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<ShipmentResponse> createShipment(
            @Valid @RequestBody CreateShipmentRequest request) {
        
        ShipmentResponse response = shippingService.createShipment(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    /**
     * Get shipment by ID
     * GET /shipping/shipments/{id}
     */
    @GetMapping("/shipments/{id}")
    @Operation(summary = "Get shipment by ID", description = "Retrieves shipment details by its unique identifier")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Shipment found"),
        @ApiResponse(responseCode = "404", description = "Shipment not found"),
        @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<ShipmentResponse> getShipmentById(
            @Parameter(description = "Shipment ID", required = true)
            @PathVariable Long id) {
        
        ShipmentResponse response = shippingService.getShipmentById(id);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Get shipment by tracking number
     * GET /shipping/track/{trackingNumber}
     */
    @GetMapping("/track/{trackingNumber}")
    @Operation(summary = "Track shipment", description = "Retrieves shipment details by tracking number")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Shipment found"),
        @ApiResponse(responseCode = "404", description = "Shipment not found")
    })
    public ResponseEntity<ShipmentResponse> trackShipment(
            @Parameter(description = "Tracking number", required = true)
            @PathVariable String trackingNumber) {
        
        ShipmentResponse response = shippingService.getShipmentByTrackingNumber(trackingNumber);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Get shipments by order ID
     * GET /shipping/orders/{orderId}/shipments
     */
    @GetMapping("/orders/{orderId}/shipments")
    @Operation(summary = "Get shipments by order ID", description = "Retrieves all shipments for a specific order")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Shipments found"),
        @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<List<ShipmentResponse>> getShipmentsByOrderId(
            @Parameter(description = "Order ID", required = true)
            @PathVariable String orderId) {
        
        List<ShipmentResponse> shipments = shippingService.getShipmentsByOrderId(orderId);
        return ResponseEntity.ok(shipments);
    }
    
    /**
     * Get shipments by customer ID
     * GET /shipping/customers/{customerId}/shipments
     */
    @GetMapping("/customers/{customerId}/shipments")
    @Operation(summary = "Get shipments by customer ID", description = "Retrieves all shipments for a specific customer")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Shipments found"),
        @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<List<ShipmentResponse>> getShipmentsByCustomerId(
            @Parameter(description = "Customer ID", required = true)
            @PathVariable String customerId) {
        
        List<ShipmentResponse> shipments = shippingService.getShipmentsByCustomerId(customerId);
        return ResponseEntity.ok(shipments);
    }
    
    /**
     * Get shipments by status
     * GET /shipping/shipments/status/{status}
     */
    @GetMapping("/shipments/status/{status}")
    @Operation(summary = "Get shipments by status", description = "Retrieves all shipments with a specific status")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Shipments found"),
        @ApiResponse(responseCode = "400", description = "Invalid status"),
        @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<ShipmentResponse>> getShipmentsByStatus(
            @Parameter(description = "Shipment status", required = true)
            @PathVariable String status) {
        
        try {
            ShipmentStatus shipmentStatus = ShipmentStatus.valueOf(status.toUpperCase());
            List<ShipmentResponse> shipments = shippingService.getShipmentsByStatus(shipmentStatus);
            return ResponseEntity.ok(shipments);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    /**
     * Update shipment status
     * PATCH /shipping/shipments/{id}/status
     */
    @PatchMapping("/shipments/{id}/status")
    @Operation(summary = "Update shipment status", description = "Updates the status of a specific shipment")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Status updated successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid status"),
        @ApiResponse(responseCode = "404", description = "Shipment not found"),
        @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ShipmentResponse> updateShipmentStatus(
            @Parameter(description = "Shipment ID", required = true)
            @PathVariable Long id,
            @Parameter(description = "New status", required = true)
            @RequestParam String status) {
        
        try {
            ShipmentStatus shipmentStatus = ShipmentStatus.valueOf(status.toUpperCase());
            ShipmentResponse response = shippingService.updateShipmentStatus(id, shipmentStatus);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    /**
     * Calculate shipping cost
     * POST /shipping/calculate-cost
     */
    @PostMapping("/calculate-cost")
    @Operation(summary = "Calculate shipping cost", description = "Calculates shipping cost based on weight, addresses, and carrier")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Cost calculated successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid parameters")
    })
    public ResponseEntity<Double> calculateShippingCost(
            @RequestParam Double weightKg,
            @RequestParam String originAddress,
            @RequestParam String destinationAddress,
            @RequestParam String carrier) {
        
        Double cost = shippingService.calculateShippingCost(weightKg, originAddress, destinationAddress, carrier);
        return ResponseEntity.ok(cost);
    }
    
    /**
     * Get available carriers
     * GET /shipping/carriers
     */
    @GetMapping("/carriers")
    @Operation(summary = "Get available carriers", description = "Retrieves list of available carriers for a region")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Carriers retrieved successfully")
    })
    public ResponseEntity<List<String>> getAvailableCarriers(
            @Parameter(description = "Region code (e.g., US, UK, DE)")
            @RequestParam(required = false) String region) {
        
        List<String> carriers = shippingService.getAvailableCarriers(region);
        return ResponseEntity.ok(carriers);
    }
    
    /**
     * Cancel shipment
     * DELETE /shipping/shipments/{id}
     */
    @DeleteMapping("/shipments/{id}")
    @Operation(summary = "Cancel shipment", description = "Cancels a shipment if it's in a cancellable state")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Shipment cancelled successfully"),
        @ApiResponse(responseCode = "400", description = "Shipment cannot be cancelled"),
        @ApiResponse(responseCode = "404", description = "Shipment not found"),
        @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<ShipmentResponse> cancelShipment(
            @Parameter(description = "Shipment ID", required = true)
            @PathVariable Long id) {
        
        ShipmentResponse response = shippingService.cancelShipment(id);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Health check endpoint
     * GET /shipping/health
     */
    @GetMapping("/health")
    @Operation(summary = "Health check", description = "Returns the health status of the shipping service")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Shipping Service is running");
    }
} 