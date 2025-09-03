package com.globalbooks.catalog;

import javax.jws.WebService;
import javax.jws.WebMethod;
import javax.jws.WebParam;
import java.util.List;

/**
 * CatalogService interface for book catalog operations
 * Provides SOAP-based web service for book information and search
 */
@WebService(targetNamespace = "http://globalbooks.com/catalog")
public interface CatalogService {
    
    /**
     * Retrieve book information by ISBN
     * @param isbn The ISBN of the book
     * @return Book object containing book details
     * @throws BookNotFoundException if book is not found
     */
    @WebMethod(operationName = "getBook")
    Book getBook(@WebParam(name = "isbn") String isbn);
    
    /**
     * Search books based on criteria
     * @param criteria Search criteria object
     * @return List of books matching the criteria
     */
    @WebMethod(operationName = "searchBooks")
    List<Book> searchBooks(@WebParam(name = "searchCriteria") SearchCriteria criteria);
    
    /**
     * Check book availability by ISBN
     * @param isbn The ISBN of the book
     * @return BookAvailability object with availability information
     */
    @WebMethod(operationName = "getBookAvailability")
    BookAvailability getBookAvailability(@WebParam(name = "isbn") String isbn);
} 