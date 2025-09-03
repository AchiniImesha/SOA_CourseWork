package com.globalbooks.orders.service;

import java.util.List;

import com.globalbooks.orders.dto.CreateOrderRequest;
import com.globalbooks.orders.dto.OrderResponse;
import com.globalbooks.orders.entity.OrderStatus;

/**
 * Service interface for order management operations
 * 
 * @author GlobalBooks Inc.
 * @version 1.0
 */
public interface OrderService {
    
    /**
     * Create a new order
     * 
     * @param createOrderRequest the order creation request
     * @return the created order response
     */
    OrderResponse createOrder(CreateOrderRequest createOrderRequest);
    
    /**
     * Get an order by its ID
     * 
     * @param id the order ID
     * @return the order response
     */
    OrderResponse getOrderById(Long id);
    
    /**
     * Get all orders with pagination and filtering
     * 
     * @param page the page number
     * @param size the page size
     * @param status the order status filter
     * @param customerId the customer ID filter
     * @return the paginated orders
     */
    List<OrderResponse> getAllOrders(int page, int size, OrderStatus status, Long customerId);
    
    /**
     * Update the status of an order
     * 
     * @param id the order ID
     * @param status the new status
     * @return the updated order response
     */
    OrderResponse updateOrderStatus(Long id, OrderStatus status);
    
    /**
     * Cancel an order
     * 
     * @param id the order ID
     * @return the cancelled order response
     */
    OrderResponse cancelOrder(Long id);
    
    /**
     * Get all orders for a specific customer
     * 
     * @param customerId the customer ID
     * @return the list of orders
     */
    List<OrderResponse> getOrdersByCustomerId(Long customerId);
} 