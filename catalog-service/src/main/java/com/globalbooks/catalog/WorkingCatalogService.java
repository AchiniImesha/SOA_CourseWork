package com.globalbooks.catalog;

import org.springframework.stereotype.Service;
import java.util.*;
import java.math.BigDecimal;

@Service
public class WorkingCatalogService {
    
    private final Map<String, Book> bookCatalog = new HashMap<>();
    
    public WorkingCatalogService() {
        initializeSampleData();
    }
    
    private void initializeSampleData() {
        // Sample books
        Book book1 = new Book();
        book1.setIsbn("978-0-7475-3269-9");
        book1.setTitle("Harry Potter and the Philosopher's Stone");
        book1.setAuthor("J.K. Rowling");
        book1.setPrice(new BigDecimal("12.99"));
        book1.setQuantity(50);
        book1.setCategory("Fantasy");
        book1.setPublisher("Bloomsbury");
        book1.setPublicationDate(new Date());
        
        Book book2 = new Book();
        book2.setIsbn("978-0-7475-3844-6");
        book2.setTitle("Harry Potter and the Chamber of Secrets");
        book2.setAuthor("J.K. Rowling");
        book2.setPrice(new BigDecimal("13.99"));
        book2.setQuantity(45);
        book2.setCategory("Fantasy");
        book2.setPublisher("Bloomsbury");
        book2.setPublicationDate(new Date());
        
        Book book3 = new Book();
        book3.setIsbn("978-0-7475-3849-1");
        book3.setTitle("Harry Potter and the Prisoner of Azkaban");
        book3.setAuthor("J.K. Rowling");
        book3.setPrice(new BigDecimal("14.99"));
        book3.setQuantity(40);
        book3.setCategory("Fantasy");
        book3.setPublisher("Bloomsbury");
        book3.setPublicationDate(new Date());
        
        bookCatalog.put(book1.getIsbn(), book1);
        bookCatalog.put(book2.getIsbn(), book2);
        bookCatalog.put(book3.getIsbn(), book3);
    }
    
    public Book getBook(String isbn) {
        return bookCatalog.get(isbn);
    }
    
    public List<Book> getAllBooks() {
        return new ArrayList<>(bookCatalog.values());
    }
    
    public List<Book> searchBooks(String author, String category) {
        List<Book> results = new ArrayList<>();
        
        for (Book book : bookCatalog.values()) {
            boolean matches = true;
            
            if (author != null && !author.isEmpty()) {
                matches = matches && book.getAuthor().contains(author);
            }
            
            if (category != null && !category.isEmpty()) {
                matches = matches && book.getCategory().equals(category);
            }
            
            if (matches) {
                results.add(book);
            }
        }
        
        return results;
    }
    
    public BookAvailability getBookAvailability(String isbn) {
        Book book = bookCatalog.get(isbn);
        if (book == null) {
            return null;
        }
        
        BookAvailability availability = new BookAvailability();
        availability.setIsbn(isbn);
        availability.setAvailable(book.getQuantity() > 0);
        availability.setQuantity(book.getQuantity());
        availability.setLastUpdated(java.time.LocalDateTime.now());
        
        return availability;
    }
} 