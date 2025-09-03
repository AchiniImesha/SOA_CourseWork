package com.globalbooks.catalog;

/**
 * CatalogServiceException
 * Custom exception for CatalogService operations
 * 
 * @author GlobalBooks Inc.
 * @version 1.0
 */
public class CatalogServiceException extends Exception {

    private String errorCode;
    private String errorMessage;
    private String timestamp;

    // Default constructor
    public CatalogServiceException() {
        super();
    }

    // Constructor with message
    public CatalogServiceException(String message) {
        super(message);
        this.errorMessage = message;
    }

    // Constructor with message and cause
    public CatalogServiceException(String message, Throwable cause) {
        super(message, cause);
        this.errorMessage = message;
    }

    // Constructor with error code and message
    public CatalogServiceException(String errorCode, String errorMessage) {
        super(errorMessage);
        this.errorCode = errorCode;
        this.errorMessage = errorMessage;
    }

    // Constructor with error code, message and cause
    public CatalogServiceException(String errorCode, String errorMessage, Throwable cause) {
        super(errorMessage, cause);
        this.errorCode = errorCode;
        this.errorMessage = errorMessage;
    }

    // Getters and Setters
    public String getErrorCode() {
        return errorCode;
    }

    public void setErrorCode(String errorCode) {
        this.errorCode = errorCode;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

    @Override
    public String toString() {
        return "CatalogServiceException{" +
                "errorCode='" + errorCode + '\'' +
                ", errorMessage='" + errorMessage + '\'' +
                ", timestamp='" + timestamp + '\'' +
                '}';
    }
} 