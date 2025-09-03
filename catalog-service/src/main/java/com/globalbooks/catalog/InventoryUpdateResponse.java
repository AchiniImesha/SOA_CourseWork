package com.globalbooks.catalog;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlType;

/**
 * InventoryUpdateResponse data model class
 * Contains the result of an inventory update operation
 * 
 * @author GlobalBooks Inc.
 * @version 1.0
 */
@XmlRootElement(name = "InventoryUpdateResponse", namespace = "http://globalbooks.com/catalog/v1")
@XmlType(name = "InventoryUpdateResponse", namespace = "http://globalbooks.com/catalog/v1")
@XmlAccessorType(XmlAccessType.FIELD)
public class InventoryUpdateResponse {

    @XmlElement(name = "success", namespace = "http://globalbooks.com/catalog/v1", required = true)
    private Boolean success;

    @XmlElement(name = "newQuantity", namespace = "http://globalbooks.com/catalog/v1", required = true)
    private Integer newQuantity;

    @XmlElement(name = "message", namespace = "http://globalbooks.com/catalog/v1", required = true)
    private String message;

    @XmlElement(name = "isbn", namespace = "http://globalbooks.com/catalog/v1")
    private String isbn;

    @XmlElement(name = "previousQuantity", namespace = "http://globalbooks.com/catalog/v1")
    private Integer previousQuantity;

    @XmlElement(name = "quantityChange", namespace = "http://globalbooks.com/catalog/v1")
    private Integer quantityChange;

    @XmlElement(name = "operation", namespace = "http://globalbooks.com/catalog/v1")
    private String operation;

    @XmlElement(name = "timestamp", namespace = "http://globalbooks.com/catalog/v1")
    private String timestamp;

    @XmlElement(name = "userId", namespace = "http://globalbooks.com/catalog/v1")
    private String userId;

    // Default constructor required by JAXB
    public InventoryUpdateResponse() {
    }

    // Constructor with required fields
    public InventoryUpdateResponse(Boolean success, Integer newQuantity, String message) {
        this.success = success;
        this.newQuantity = newQuantity;
        this.message = message;
    }

    // Getters and Setters
    public Boolean getSuccess() {
        return success;
    }

    public void setSuccess(Boolean success) {
        this.success = success;
    }

    public Integer getNewQuantity() {
        return newQuantity;
    }

    public void setNewQuantity(Integer newQuantity) {
        this.newQuantity = newQuantity;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public Integer getPreviousQuantity() {
        return previousQuantity;
    }

    public void setPreviousQuantity(Integer previousQuantity) {
        this.previousQuantity = previousQuantity;
    }

    public Integer getQuantityChange() {
        return quantityChange;
    }

    public void setQuantityChange(Integer quantityChange) {
        this.quantityChange = quantityChange;
    }

    public String getOperation() {
        return operation;
    }

    public void setOperation(String operation) {
        this.operation = operation;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    @Override
    public String toString() {
        return "InventoryUpdateResponse{" +
                "success=" + success +
                ", newQuantity=" + newQuantity +
                ", message='" + message + '\'' +
                ", isbn='" + isbn + '\'' +
                ", previousQuantity=" + previousQuantity +
                ", quantityChange=" + quantityChange +
                ", operation='" + operation + '\'' +
                ", timestamp='" + timestamp + '\'' +
                ", userId='" + userId + '\'' +
                '}';
    }
} 