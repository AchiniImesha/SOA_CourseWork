package com.globalbooks.catalog;

/**
 * Exception thrown when a book is not found in the catalog
 */
public class BookNotFoundException extends RuntimeException {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * Constructs a new BookNotFoundException with the specified detail message
     * @param message the detail message
     */
    public BookNotFoundException(String message) {
        super(message);
    }
    
    /**
     * Constructs a new BookNotFoundException with the specified detail message and cause
     * @param message the detail message
     * @param cause the cause
     */
    public BookNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
    
    /**
     * Constructs a new BookNotFoundException with the specified cause
     * @param cause the cause
     */
    public BookNotFoundException(Throwable cause) {
        super(cause);
    }
} 