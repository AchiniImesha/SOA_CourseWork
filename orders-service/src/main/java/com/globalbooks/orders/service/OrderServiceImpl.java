package com.globalbooks.orders.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.globalbooks.orders.dto.CreateOrderItemRequest;
import com.globalbooks.orders.dto.CreateOrderRequest;
import com.globalbooks.orders.dto.OrderResponse;
import com.globalbooks.orders.entity.Order;
import com.globalbooks.orders.entity.OrderItem;
import com.globalbooks.orders.entity.OrderStatus;

/**
 * Implementation of the OrderService interface
 * 
 * @author GlobalBooks Inc.
 * @version 1.0
 */
@Service
public class OrderServiceImpl implements OrderService {
    
    // In-memory storage for demo purposes
    private final List<Order> orders = new ArrayList<>();
    private Long nextId = 1L;
    
    @Override
    public OrderResponse createOrder(CreateOrderRequest createOrderRequest) {
        // Generate order number
        String orderNumber = "ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        
        // Create order items
        List<OrderItem> orderItems = new ArrayList<>();
        BigDecimal totalAmount = BigDecimal.ZERO;
        
        for (CreateOrderItemRequest itemRequest : createOrderRequest.getOrderItems()) {
            // For demo purposes, create mock data since the DTO only has ISBN and quantity
            OrderItem orderItem = new OrderItem(
                itemRequest.getIsbn(),
                "Sample Book Title", // Mock title
                "Sample Author",     // Mock author
                itemRequest.getQuantity(),
                new BigDecimal("19.99"), // Mock unit price
                "Fiction"           // Mock category
            );
            orderItems.add(orderItem);
            totalAmount = totalAmount.add(orderItem.getPrice());
        }
        
        // Create order
        Order order = new Order(
            orderNumber,
            createOrderRequest.getCustomerId(),
            createOrderRequest.getCustomerEmail(),
            createOrderRequest.getCustomerName(),
            totalAmount,
            createOrderRequest.getShippingAddress(),
            createOrderRequest.getBillingAddress()
        );
        
        order.setId(nextId++);
        order.setOrderItems(orderItems);
        
        // Set order reference in items
        for (OrderItem item : orderItems) {
            item.setOrder(order);
        }
        
        orders.add(order);
        
        return new OrderResponse(order);
    }
    
    @Override
    public OrderResponse getOrderById(Long id) {
        Order order = orders.stream()
            .filter(o -> o.getId().equals(id))
            .findFirst()
            .orElse(null);
            
        if (order == null) {
            throw new RuntimeException("Order not found with ID: " + id);
        }
        
        return new OrderResponse(order);
    }
    
    @Override
    public List<OrderResponse> getAllOrders(int page, int size, OrderStatus status, Long customerId) {
        List<Order> filteredOrders = orders.stream()
            .filter(o -> status == null || o.getStatus() == status)
            .filter(o -> customerId == null || o.getCustomerId().equals(customerId))
            .toList();
            
        // Simple pagination
        int start = page * size;
        int end = Math.min(start + size, filteredOrders.size());
        
        if (start >= filteredOrders.size()) {
            return new ArrayList<>();
        }
        
        return filteredOrders.subList(start, end).stream()
            .map(OrderResponse::new)
            .toList();
    }
    
    @Override
    public OrderResponse updateOrderStatus(Long id, OrderStatus status) {
        Order order = orders.stream()
            .filter(o -> o.getId().equals(id))
            .findFirst()
            .orElse(null);
            
        if (order == null) {
            throw new RuntimeException("Order not found with ID: " + id);
        }
        
        order.setStatus(status);
        order.setUpdatedAt(LocalDateTime.now());
        
        return new OrderResponse(order);
    }
    
    @Override
    public OrderResponse cancelOrder(Long id) {
        Order order = orders.stream()
            .filter(o -> o.getId().equals(id))
            .findFirst()
            .orElse(null);
            
        if (order == null) {
            throw new RuntimeException("Order not found with ID: " + id);
        }
        
        order.setStatus(OrderStatus.CANCELLED);
        order.setUpdatedAt(LocalDateTime.now());
        
        return new OrderResponse(order);
    }
    
    @Override
    public List<OrderResponse> getOrdersByCustomerId(Long customerId) {
        return orders.stream()
            .filter(o -> o.getCustomerId().equals(customerId))
            .map(OrderResponse::new)
            .toList();
    }
} 