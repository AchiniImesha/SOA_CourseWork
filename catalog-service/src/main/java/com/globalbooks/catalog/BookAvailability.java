package com.globalbooks.catalog;

import javax.xml.bind.annotation.*;
import java.time.LocalDateTime;

/**
 * Book availability information
 */
@XmlRootElement(name = "BookAvailability", namespace = "http://globalbooks.com/catalog")
@XmlAccessorType(XmlAccessType.FIELD)
public class BookAvailability {
    
    @XmlElement(name = "isbn", namespace = "http://globalbooks.com/catalog")
    private String isbn;
    
    @XmlElement(name = "available", namespace = "http://globalbooks.com/catalog")
    private Boolean available;
    
    @XmlElement(name = "quantity", namespace = "http://globalbooks.com/catalog")
    private Integer quantity;
    
    @XmlElement(name = "expectedRestockDate", namespace = "http://globalbooks.com/catalog")
    private LocalDateTime expectedRestockDate;
    
    @XmlElement(name = "location", namespace = "http://globalbooks.com/catalog")
    private String location;
    
    @XmlElement(name = "lastUpdated", namespace = "http://globalbooks.com/catalog")
    private LocalDateTime lastUpdated;
    
    // Default constructor
    public BookAvailability() {}
    
    // Constructor with required fields
    public BookAvailability(String isbn, Boolean available, Integer quantity) {
        this.isbn = isbn;
        this.available = available;
        this.quantity = quantity;
        this.lastUpdated = LocalDateTime.now();
    }
    
    // Getters and Setters
    public String getIsbn() {
        return isbn;
    }
    
    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }
    
    public Boolean getAvailable() {
        return available;
    }
    
    public void setAvailable(Boolean available) {
        this.available = available;
    }
    
    public Integer getQuantity() {
        return quantity;
    }
    
    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }
    
    public LocalDateTime getExpectedRestockDate() {
        return expectedRestockDate;
    }
    
    public void setExpectedRestockDate(LocalDateTime expectedRestockDate) {
        this.expectedRestockDate = expectedRestockDate;
    }
    
    public String getLocation() {
        return location;
    }
    
    public void setLocation(String location) {
        this.location = location;
    }
    
    public LocalDateTime getLastUpdated() {
        return lastUpdated;
    }
    
    public void setLastUpdated(LocalDateTime lastUpdated) {
        this.lastUpdated = lastUpdated;
    }
    
    @Override
    public String toString() {
        return "BookAvailability{" +
                "isbn='" + isbn + '\'' +
                ", available=" + available +
                ", quantity=" + quantity +
                ", expectedRestockDate=" + expectedRestockDate +
                ", location='" + location + '\'' +
                ", lastUpdated=" + lastUpdated +
                '}';
    }
} 