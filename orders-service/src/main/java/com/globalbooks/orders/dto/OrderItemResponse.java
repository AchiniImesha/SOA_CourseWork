package com.globalbooks.orders.dto;

import com.globalbooks.orders.entity.OrderItem;

import java.math.BigDecimal;

/**
 * DTO for order item responses
 */
public class OrderItemResponse {
    
    private Long id;
    private String isbn;
    private String title;
    private String author;
    private Integer quantity;
    private BigDecimal unitPrice;
    private BigDecimal price;
    private String category;
    
    // Default constructor
    public OrderItemResponse() {}
    
    // Constructor from OrderItem entity
    public OrderItemResponse(OrderItem orderItem) {
        this.id = orderItem.getId();
        this.isbn = orderItem.getIsbn();
        this.title = orderItem.getTitle();
        this.author = orderItem.getAuthor();
        this.quantity = orderItem.getQuantity();
        this.unitPrice = orderItem.getUnitPrice();
        this.price = orderItem.getPrice();
        this.category = orderItem.getCategory();
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getIsbn() {
        return isbn;
    }
    
    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }
    
    public String getTitle() {
        return title;
    }
    
    public void setTitle(String title) {
        this.title = title;
    }
    
    public String getAuthor() {
        return author;
    }
    
    public void setAuthor(String author) {
        this.author = author;
    }
    
    public Integer getQuantity() {
        return quantity;
    }
    
    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }
    
    public BigDecimal getUnitPrice() {
        return unitPrice;
    }
    
    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }
    
    public BigDecimal getPrice() {
        return price;
    }
    
    public void setPrice(BigDecimal price) {
        this.price = price;
    }
    
    public String getCategory() {
        return category;
    }
    
    public void setCategory(String category) {
        this.category = category;
    }
    
    @Override
    public String toString() {
        return "OrderItemResponse{" +
                "id=" + id +
                ", isbn='" + isbn + '\'' +
                ", title='" + title + '\'' +
                ", author='" + author + '\'' +
                ", quantity=" + quantity +
                ", unitPrice=" + unitPrice +
                ", price=" + price +
                ", category='" + category + '\'' +
                '}';
    }
} 