package com.globalbooks.catalog;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlType;
import java.math.BigDecimal;

/**
 * PriceLookupResponse data model class
 * Contains pricing and availability information for a book
 * 
 * @author GlobalBooks Inc.
 * @version 1.0
 */
@XmlRootElement(name = "PriceLookupResponse", namespace = "http://globalbooks.com/catalog/v1")
@XmlType(name = "PriceLookupResponse", namespace = "http://globalbooks.com/catalog/v1")
@XmlAccessorType(XmlAccessType.FIELD)
public class PriceLookupResponse {

    @XmlElement(name = "isbn", namespace = "http://globalbooks.com/catalog/v1", required = true)
    private String isbn;

    @XmlElement(name = "unitPrice", namespace = "http://globalbooks.com/catalog/v1", required = true)
    private BigDecimal unitPrice;

    @XmlElement(name = "totalPrice", namespace = "http://globalbooks.com/catalog/v1", required = true)
    private BigDecimal totalPrice;

    @XmlElement(name = "discount", namespace = "http://globalbooks.com/catalog/v1", required = true)
    private BigDecimal discount;

    @XmlElement(name = "available", namespace = "http://globalbooks.com/catalog/v1", required = true)
    private Boolean available;

    @XmlElement(name = "quantity", namespace = "http://globalbooks.com/catalog/v1")
    private Integer quantity;

    @XmlElement(name = "currency", namespace = "http://globalbooks.com/catalog/v1")
    private String currency;

    @XmlElement(name = "discountPercentage", namespace = "http://globalbooks.com/catalog/v1")
    private BigDecimal discountPercentage;

    @XmlElement(name = "taxRate", namespace = "http://globalbooks.com/catalog/v1")
    private BigDecimal taxRate;

    @XmlElement(name = "taxAmount", namespace = "http://globalbooks.com/catalog/v1")
    private BigDecimal taxAmount;

    @XmlElement(name = "finalPrice", namespace = "http://globalbooks.com/catalog/v1")
    private BigDecimal finalPrice;

    @XmlElement(name = "priceValidUntil", namespace = "http://globalbooks.com/catalog/v1")
    private String priceValidUntil;

    // Default constructor required by JAXB
    public PriceLookupResponse() {
    }

    // Constructor with required fields
    public PriceLookupResponse(String isbn, BigDecimal unitPrice, BigDecimal totalPrice, 
                              BigDecimal discount, Boolean available) {
        this.isbn = isbn;
        this.unitPrice = unitPrice;
        this.totalPrice = totalPrice;
        this.discount = discount;
        this.available = available;
    }

    // Getters and Setters
    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }

    public BigDecimal getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(BigDecimal totalPrice) {
        this.totalPrice = totalPrice;
    }

    public BigDecimal getDiscount() {
        return discount;
    }

    public void setDiscount(BigDecimal discount) {
        this.discount = discount;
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

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public BigDecimal getDiscountPercentage() {
        return discountPercentage;
    }

    public void setDiscountPercentage(BigDecimal discountPercentage) {
        this.discountPercentage = discountPercentage;
    }

    public BigDecimal getTaxRate() {
        return taxRate;
    }

    public void setTaxRate(BigDecimal taxRate) {
        this.taxRate = taxRate;
    }

    public BigDecimal getTaxAmount() {
        return taxAmount;
    }

    public void setTaxAmount(BigDecimal taxAmount) {
        this.taxAmount = taxAmount;
    }

    public BigDecimal getFinalPrice() {
        return finalPrice;
    }

    public void setFinalPrice(BigDecimal finalPrice) {
        this.finalPrice = finalPrice;
    }

    public String getPriceValidUntil() {
        return priceValidUntil;
    }

    public void setPriceValidUntil(String priceValidUntil) {
        this.priceValidUntil = priceValidUntil;
    }

    @Override
    public String toString() {
        return "PriceLookupResponse{" +
                "isbn='" + isbn + '\'' +
                ", unitPrice=" + unitPrice +
                ", totalPrice=" + totalPrice +
                ", discount=" + discount +
                ", available=" + available +
                ", quantity=" + quantity +
                ", currency='" + currency + '\'' +
                ", discountPercentage=" + discountPercentage +
                ", taxRate=" + taxRate +
                ", taxAmount=" + taxAmount +
                ", finalPrice=" + finalPrice +
                ", priceValidUntil='" + priceValidUntil + '\'' +
                '}';
    }
} 