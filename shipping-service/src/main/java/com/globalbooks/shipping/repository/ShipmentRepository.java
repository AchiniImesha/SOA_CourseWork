package com.globalbooks.shipping.repository;

import com.globalbooks.shipping.entity.Shipment;
import com.globalbooks.shipping.entity.ShipmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * ShipmentRepository - Data access layer for Shipment entities
 * 
 * This repository provides methods for database operations on shipments
 * including custom queries for business logic requirements.
 * 
 * @author GlobalBooks Development Team
 * @version 1.0.0
 * @since 2025-08-10
 */
@Repository
public interface ShipmentRepository extends JpaRepository<Shipment, Long> {
    
    /**
     * Find shipment by tracking number
     * @param trackingNumber the tracking number to search for
     * @return optional shipment
     */
    Optional<Shipment> findByTrackingNumber(String trackingNumber);
    
    /**
     * Find shipments by order ID
     * @param orderId the order ID to search for
     * @return list of shipments
     */
    List<Shipment> findByOrderId(String orderId);
    
    /**
     * Find shipments by customer ID
     * @param customerId the customer ID to search for
     * @return list of shipments
     */
    List<Shipment> findByCustomerId(String customerId);
    
    /**
     * Find shipments by status
     * @param status the shipment status to search for
     * @return list of shipments
     */
    List<Shipment> findByStatus(ShipmentStatus status);
    
    /**
     * Find shipments by carrier
     * @param carrier the carrier to search for
     * @return list of shipments
     */
    List<Shipment> findByCarrier(String carrier);
    
    /**
     * Find shipments by order ID and status
     * @param orderId the order ID
     * @param status the shipment status
     * @return list of shipments
     */
    List<Shipment> findByOrderIdAndStatus(String orderId, ShipmentStatus status);
    
    /**
     * Find shipments by customer ID and status
     * @param customerId the customer ID
     * @param status the shipment status
     * @return list of shipments
     */
    List<Shipment> findByCustomerIdAndStatus(String customerId, ShipmentStatus status);
    
    /**
     * Check if shipment exists by tracking number
     * @param trackingNumber the tracking number to check
     * @return true if exists
     */
    boolean existsByTrackingNumber(String trackingNumber);
    
    /**
     * Check if shipment exists by order ID
     * @param orderId the order ID to check
     * @return true if exists
     */
    boolean existsByOrderId(String orderId);
    
    /**
     * Find shipments created within a date range
     * @param startDate start date (inclusive)
     * @param endDate end date (inclusive)
     * @return list of shipments
     */
    @Query("SELECT s FROM Shipment s WHERE s.createdAt BETWEEN :startDate AND :endDate")
    List<Shipment> findShipmentsByDateRange(@Param("startDate") java.time.LocalDateTime startDate, 
                                           @Param("endDate") java.time.LocalDateTime endDate);
    
    /**
     * Find shipments by destination address pattern
     * @param addressPattern the address pattern to search for
     * @return list of shipments
     */
    @Query("SELECT s FROM Shipment s WHERE s.destinationAddress LIKE %:addressPattern%")
    List<Shipment> findByDestinationAddressPattern(@Param("addressPattern") String addressPattern);
    
    /**
     * Count shipments by status
     * @param status the shipment status
     * @return count of shipments
     */
    long countByStatus(ShipmentStatus status);
    
    /**
     * Find shipments that need status updates (older than specified days)
     * @param daysOld minimum days old
     * @return list of shipments
     */
    @Query("SELECT s FROM Shipment s WHERE s.status IN ('IN_TRANSIT', 'OUT_FOR_DELIVERY') " +
           "AND s.updatedAt < :cutoffDate")
    List<Shipment> findShipmentsNeedingStatusUpdate(@Param("cutoffDate") java.time.LocalDateTime cutoffDate);
} 