package com.globalbooks.catalog;

import javax.xml.bind.annotation.*;
import java.math.BigDecimal;

/**
 * Search criteria for book search operations
 */
@XmlRootElement(name = "SearchCriteria", namespace = "http://globalbooks.com/catalog")
@XmlAccessorType(XmlAccessType.FIELD)
public class SearchCriteria {
    
    @XmlElement(name = "title", namespace = "http://globalbooks.com/catalog")
    private String title;
    
    @XmlElement(name = "author", namespace = "http://globalbooks.com/catalog")
    private String author;
    
    @XmlElement(name = "minPrice", namespace = "http://globalbooks.com/catalog")
    private BigDecimal minPrice;
    
    @XmlElement(name = "maxPrice", namespace = "http://globalbooks.com/catalog")
    private BigDecimal maxPrice;
    
    @XmlElement(name = "category", namespace = "http://globalbooks.com/catalog")
    private String category;
    
    @XmlElement(name = "availableOnly", namespace = "http://globalbooks.com/catalog")
    private Boolean availableOnly;
    
    @XmlElement(name = "publisher", namespace = "http://globalbooks.com/catalog")
    private String publisher;
    
    @XmlElement(name = "language", namespace = "http://globalbooks.com/catalog")
    private String language;
    
    @XmlElement(name = "publicationYear", namespace = "http://globalbooks.com/catalog")
    private Integer publicationYear;
    
    // Default constructor
    public SearchCriteria() {}
    
    // Constructor with common search parameters
    public SearchCriteria(String title, String author, BigDecimal minPrice, BigDecimal maxPrice) {
        this.title = title;
        this.author = author;
        this.minPrice = minPrice;
        this.maxPrice = maxPrice;
        this.availableOnly = false;
    }
    
    // Getters and Setters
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
    
    public BigDecimal getMinPrice() {
        return minPrice;
    }
    
    public void setMinPrice(BigDecimal minPrice) {
        this.minPrice = minPrice;
    }
    
    public BigDecimal getMaxPrice() {
        return maxPrice;
    }
    
    public void setMaxPrice(BigDecimal maxPrice) {
        this.maxPrice = maxPrice;
    }
    
    public String getCategory() {
        return category;
    }
    
    public void setCategory(String category) {
        this.category = category;
    }
    
    public Boolean getAvailableOnly() {
        return availableOnly;
    }
    
    public void setAvailableOnly(Boolean availableOnly) {
        this.availableOnly = availableOnly;
    }
    
    public String getPublisher() {
        return publisher;
    }
    
    public void setPublisher(String publisher) {
        this.publisher = publisher;
    }
    
    public String getLanguage() {
        return language;
    }
    
    public void setLanguage(String language) {
        this.language = language;
    }
    
    public Integer getPublicationYear() {
        return publicationYear;
    }
    
    public void setPublicationYear(Integer publicationYear) {
        this.publicationYear = publicationYear;
    }
    
    @Override
    public String toString() {
        return "SearchCriteria{" +
                "title='" + title + '\'' +
                ", author='" + author + '\'' +
                ", minPrice=" + minPrice +
                ", maxPrice=" + maxPrice +
                ", category='" + category + '\'' +
                ", availableOnly=" + availableOnly +
                ", publisher='" + publisher + '\'' +
                ", language='" + language + '\'' +
                ", publicationYear=" + publicationYear +
                '}';
    }
} 