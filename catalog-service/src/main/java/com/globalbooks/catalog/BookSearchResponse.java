package com.globalbooks.catalog;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlType;
import java.util.List;

/**
 * BookSearchResponse data model class
 * Contains the results of a book search operation
 * 
 * @author GlobalBooks Inc.
 * @version 1.0
 */
@XmlRootElement(name = "BookSearchResponse", namespace = "http://globalbooks.com/catalog/v1")
@XmlType(name = "BookSearchResponse", namespace = "http://globalbooks.com/catalog/v1")
@XmlAccessorType(XmlAccessType.FIELD)
public class BookSearchResponse {

    @XmlElement(name = "books", namespace = "http://globalbooks.com/catalog/v1", required = true)
    private List<Book> books;

    @XmlElement(name = "totalCount", namespace = "http://globalbooks.com/catalog/v1", required = true)
    private Integer totalCount;

    @XmlElement(name = "searchTime", namespace = "http://globalbooks.com/catalog/v1", required = true)
    private Long searchTime;

    @XmlElement(name = "pageNumber", namespace = "http://globalbooks.com/catalog/v1")
    private Integer pageNumber;

    @XmlElement(name = "pageSize", namespace = "http://globalbooks.com/catalog/v1")
    private Integer pageSize;

    @XmlElement(name = "totalPages", namespace = "http://globalbooks.com/catalog/v1")
    private Integer totalPages;

    @XmlElement(name = "searchTerm", namespace = "http://globalbooks.com/catalog/v1")
    private String searchTerm;

    @XmlElement(name = "filters", namespace = "http://globalbooks.com/catalog/v1")
    private String filters;

    // Default constructor required by JAXB
    public BookSearchResponse() {
    }

    // Constructor with required fields
    public BookSearchResponse(List<Book> books, Integer totalCount, Long searchTime) {
        this.books = books;
        this.totalCount = totalCount;
        this.searchTime = searchTime;
    }

    // Getters and Setters
    public List<Book> getBooks() {
        return books;
    }

    public void setBooks(List<Book> books) {
        this.books = books;
    }

    public Integer getTotalCount() {
        return totalCount;
    }

    public void setTotalCount(Integer totalCount) {
        this.totalCount = totalCount;
    }

    public Long getSearchTime() {
        return searchTime;
    }

    public void setSearchTime(Long searchTime) {
        this.searchTime = searchTime;
    }

    public Integer getPageNumber() {
        return pageNumber;
    }

    public void setPageNumber(Integer pageNumber) {
        this.pageNumber = pageNumber;
    }

    public Integer getPageSize() {
        return pageSize;
    }

    public void setPageSize(Integer pageSize) {
        this.pageSize = pageSize;
    }

    public Integer getTotalPages() {
        return totalPages;
    }

    public void setTotalPages(Integer totalPages) {
        this.totalPages = totalPages;
    }

    public String getSearchTerm() {
        return searchTerm;
    }

    public void setSearchTerm(String searchTerm) {
        this.searchTerm = searchTerm;
    }

    public String getFilters() {
        return filters;
    }

    public void setFilters(String filters) {
        this.filters = filters;
    }

    @Override
    public String toString() {
        return "BookSearchResponse{" +
                "books=" + books +
                ", totalCount=" + totalCount +
                ", searchTime=" + searchTime +
                ", pageNumber=" + pageNumber +
                ", pageSize=" + pageSize +
                ", totalPages=" + totalPages +
                ", searchTerm='" + searchTerm + '\'' +
                ", filters='" + filters + '\'' +
                '}';
    }
} 