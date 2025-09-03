package com.globalbooks.orders.dto;

import javax.validation.constraints.*;

/**
 * DTO for creating an order item
 */
public class CreateOrderItemRequest {
    
    @NotBlank(message = "ISBN is required")
    @Pattern(regexp = "^(?:\\d{10}|\\d{13})$", message = "ISBN must be 10 or 13 digits")
    private String isbn;
    
    @NotNull(message = "Quantity is required")
    @Min(value = 1, message = "Quantity must be at least 1")
    @Max(value = 100, message = "Quantity cannot exceed 100")
    private Integer quantity;
    
    // Default constructor
    public CreateOrderItemRequest() {}
    
    // Constructor with required fields
    public CreateOrderItemRequest(String isbn, Integer quantity) {
        this.isbn = isbn;
        this.quantity = quantity;
    }
    
    // Getters and Setters
    public String getIsbn() {
        return isbn;
    }
    
    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }
    
    public Integer getQuantity() {
        return quantity;
    }
    
    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }
    
    @Override
    public String toString() {
        return "CreateOrderItemRequest{" +
                "isbn='" + isbn + '\'' +
                ", quantity=" + quantity +
                '}';
    }
} 