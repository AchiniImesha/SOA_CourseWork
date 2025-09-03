package com.globalbooks.catalog;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlType;
import java.math.BigDecimal;
import java.util.Date;

/**
 * Book data model class
 * Represents a book in the catalog with all its attributes
 * 
 * @author GlobalBooks Inc.
 * @version 1.0
 */
@XmlRootElement(name = "Book", namespace = "http://globalbooks.com/catalog/v1")
@XmlType(name = "Book", namespace = "http://globalbooks.com/catalog/v1")
@XmlAccessorType(XmlAccessType.FIELD)
public class Book {

    @XmlElement(name = "isbn", namespace = "http://globalbooks.com/catalog/v1", required = true)
    private String isbn;

    @XmlElement(name = "title", namespace = "http://globalbooks.com/catalog/v1", required = true)
    private String title;

    @XmlElement(name = "author", namespace = "http://globalbooks.com/catalog/v1", required = true)
    private String author;

    @XmlElement(name = "price", namespace = "http://globalbooks.com/catalog/v1", required = true)
    private BigDecimal price;

    @XmlElement(name = "quantity", namespace = "http://globalbooks.com/catalog/v1", required = true)
    private Integer quantity;

    @XmlElement(name = "category", namespace = "http://globalbooks.com/catalog/v1", required = true)
    private String category;

    @XmlElement(name = "publisher", namespace = "http://globalbooks.com/catalog/v1", required = true)
    private String publisher;

    @XmlElement(name = "publicationDate", namespace = "http://globalbooks.com/catalog/v1", required = true)
    private Date publicationDate;

    @XmlElement(name = "description", namespace = "http://globalbooks.com/catalog/v1")
    private String description;

    @XmlElement(name = "language", namespace = "http://globalbooks.com/catalog/v1")
    private String language;

    @XmlElement(name = "pageCount", namespace = "http://globalbooks.com/catalog/v1")
    private Integer pageCount;

    @XmlElement(name = "format", namespace = "http://globalbooks.com/catalog/v1")
    private String format;

    @XmlElement(name = "isbn13", namespace = "http://globalbooks.com/catalog/v1")
    private String isbn13;

    @XmlElement(name = "isbn10", namespace = "http://globalbooks.com/catalog/v1")
    private String isbn10;

    // Default constructor required by JAXB
    public Book() {
    }

    // Constructor with required fields
    public Book(String isbn, String title, String author, BigDecimal price, 
                Integer quantity, String category, String publisher, Date publicationDate) {
        this.isbn = isbn;
        this.title = title;
        this.author = author;
        this.price = price;
        this.quantity = quantity;
        this.category = category;
        this.publisher = publisher;
        this.publicationDate = publicationDate;
    }

    // Getters and Setters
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

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getPublisher() {
        return publisher;
    }

    public void setPublisher(String publisher) {
        this.publisher = publisher;
    }

    public Date getPublicationDate() {
        return publicationDate;
    }

    public void setPublicationDate(Date publicationDate) {
        this.publicationDate = publicationDate;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public Integer getPageCount() {
        return pageCount;
    }

    public void setPageCount(Integer pageCount) {
        this.pageCount = pageCount;
    }

    public String getFormat() {
        return format;
    }

    public void setFormat(String format) {
        this.format = format;
    }

    public String getIsbn13() {
        return isbn13;
    }

    public void setIsbn13(String isbn13) {
        this.isbn13 = isbn13;
    }

    public String getIsbn10() {
        return isbn10;
    }

    public void setIsbn10(String isbn10) {
        this.isbn10 = isbn10;
    }

    @Override
    public String toString() {
        return "Book{" +
                "isbn='" + isbn + '\'' +
                ", title='" + title + '\'' +
                ", author='" + author + '\'' +
                ", price=" + price +
                ", quantity=" + quantity +
                ", category='" + category + '\'' +
                ", publisher='" + publisher + '\'' +
                ", publicationDate=" + publicationDate +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Book book = (Book) o;
        return isbn != null ? isbn.equals(book.isbn) : book.isbn == null;
    }

    @Override
    public int hashCode() {
        return isbn != null ? isbn.hashCode() : 0;
    }
} 