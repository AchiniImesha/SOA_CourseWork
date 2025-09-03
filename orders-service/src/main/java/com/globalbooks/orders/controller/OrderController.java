package com.globalbooks.orders.controller;

import java.util.List;

import javax.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.globalbooks.orders.dto.CreateOrderRequest;
import com.globalbooks.orders.dto.OrderResponse;
import com.globalbooks.orders.entity.OrderStatus;
import com.globalbooks.orders.service.OrderService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * OrderController
 * 
 * REST API controller for order management operations
 * Provides endpoints for creating, retrieving, and managing orders
 * 
 * @author GlobalBooks Inc.
 * @version 1.0
 */
@RestController
@RequestMapping("/api/v1/orders")
@Validated
@Tag(name = "Orders", description = "Order management operations")
public class OrderController {

    private final OrderService orderService;

    @Autowired
    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    /**
     * Create a new order
     * 
     * @param createOrderRequest The order creation request
     * @return Created order response
     */
    @PostMapping
    @Operation(
        summary = "Create a new order",
        description = "Creates a new order with the provided details"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Order created successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid request data"),
        @ApiResponse(responseCode = "401", description = "Unauthorized"),
        @ApiResponse(responseCode = "403", description = "Forbidden"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<OrderResponse> createOrder(
            @Valid @RequestBody CreateOrderRequest createOrderRequest) {
        
        OrderResponse orderResponse = orderService.createOrder(createOrderRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(orderResponse);
    }

    /**
     * Get order by ID
     * 
     * @param id The order ID
     * @return Order response
     */
    @GetMapping("/{id}")
    @Operation(
        summary = "Get order by ID",
        description = "Retrieves an order by its unique identifier"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Order retrieved successfully"),
        @ApiResponse(responseCode = "404", description = "Order not found"),
        @ApiResponse(responseCode = "401", description = "Unauthorized"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<OrderResponse> getOrder(
            @Parameter(description = "Order ID", required = true)
            @PathVariable Long id) {
        
        OrderResponse orderResponse = orderService.getOrderById(id);
        return ResponseEntity.ok(orderResponse);
    }

    /**
     * Get all orders with pagination and filtering
     * 
     * @param page Page number (0-based)
     * @param size Page size
     * @param status Order status filter
     * @param customerId Customer ID filter
     * @return List of orders
     */
    @GetMapping
    @Operation(
        summary = "Get all orders",
        description = "Retrieves a paginated list of orders with optional filtering"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Orders retrieved successfully"),
        @ApiResponse(responseCode = "401", description = "Unauthorized"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<OrderResponse>> getAllOrders(
            @Parameter(description = "Page number (0-based)")
            @RequestParam(defaultValue = "0") int page,
            
            @Parameter(description = "Page size")
            @RequestParam(defaultValue = "20") int size,
            
            @Parameter(description = "Order status filter")
            @RequestParam(required = false) String status,
            
            @Parameter(description = "Customer ID filter")
            @RequestParam(required = false) Long customerId) {
        
        OrderStatus orderStatus = status != null ? OrderStatus.valueOf(status.toUpperCase()) : null;
        List<OrderResponse> orders = orderService.getAllOrders(page, size, orderStatus, customerId);
        return ResponseEntity.ok(orders);
    }

    /**
     * Update order status
     * 
     * @param id The order ID
     * @param status The new status
     * @return Updated order response
     */
    @PatchMapping("/{id}/status")
    @Operation(
        summary = "Update order status",
        description = "Updates the status of an existing order"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Order status updated successfully"),
        @ApiResponse(responseCode = "404", description = "Order not found"),
        @ApiResponse(responseCode = "400", description = "Invalid status"),
        @ApiResponse(responseCode = "401", description = "Unauthorized"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<OrderResponse> updateOrderStatus(
            @Parameter(description = "Order ID", required = true)
            @PathVariable Long id,
            
            @Parameter(description = "New order status", required = true)
            @RequestParam String status) {
        
        OrderStatus orderStatus = OrderStatus.valueOf(status.toUpperCase());
        OrderResponse orderResponse = orderService.updateOrderStatus(id, orderStatus);
        return ResponseEntity.ok(orderResponse);
    }

    /**
     * Cancel an order
     * 
     * @param id The order ID
     * @return Cancelled order response
     */
    @DeleteMapping("/{id}")
    @Operation(
        summary = "Cancel an order",
        description = "Cancels an existing order"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Order cancelled successfully"),
        @ApiResponse(responseCode = "404", description = "Order not found"),
        @ApiResponse(responseCode = "400", description = "Order cannot be cancelled"),
        @ApiResponse(responseCode = "401", description = "Unauthorized"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<OrderResponse> cancelOrder(
            @Parameter(description = "Order ID", required = true)
            @PathVariable Long id) {
        
        OrderResponse orderResponse = orderService.cancelOrder(id);
        return ResponseEntity.ok(orderResponse);
    }

    /**
     * Get orders by customer ID
     * 
     * @param customerId The customer ID
     * @return List of customer orders
     */
    @GetMapping("/customer/{customerId}")
    @Operation(
        summary = "Get orders by customer ID",
        description = "Retrieves all orders for a specific customer"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Customer orders retrieved successfully"),
        @ApiResponse(responseCode = "401", description = "Unauthorized"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<List<OrderResponse>> getOrdersByCustomer(
            @Parameter(description = "Customer ID", required = true)
            @PathVariable Long customerId) {
        
        List<OrderResponse> orders = orderService.getOrdersByCustomerId(customerId);
        return ResponseEntity.ok(orders);
    }

    /**
     * Health check endpoint
     * 
     * @return Health status
     */
    @GetMapping("/health")
    @Operation(
        summary = "Health check",
        description = "Returns the health status of the orders service"
    )
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Orders Service is healthy");
    }
} 