package com.globalbooks.shipping.config;

import com.globalbooks.shipping.entity.Carrier;
import com.globalbooks.shipping.entity.Shipment;
import com.globalbooks.shipping.entity.ShipmentStatus;
import com.globalbooks.shipping.repository.ShipmentRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DataInitializer - Populates the database with sample shipping data
 * 
 * This component runs on application startup to create sample shipments
 * for testing and demonstration purposes.
 * 
 * @author GlobalBooks Development Team
 * @version 1.0.0
 * @since 2025-08-10
 */
@Component
public class DataInitializer implements CommandLineRunner {
    
    private final ShipmentRepository shipmentRepository;
    
    @Autowired
    public DataInitializer(ShipmentRepository shipmentRepository) {
        this.shipmentRepository = shipmentRepository;
    }
    
    @Override
    public void run(String... args) throws Exception {
        // Only initialize if no shipments exist
        if (shipmentRepository.count() == 0) {
            initializeSampleData();
        }
    }
    
    private void initializeSampleData() {
        // Sample Shipment 1 - Domestic USPS
        Shipment shipment1 = new Shipment();
        shipment1.setOrderId("ORD-2025-001");
        shipment1.setCustomerId("CUST-001");
        shipment1.setTrackingNumber("USPS123456789");
        shipment1.setStatus(ShipmentStatus.IN_TRANSIT);
        shipment1.setCarrier(Carrier.USPS);
        shipment1.setOriginAddress("123 Main Street, New York, NY 10001, United States");
        shipment1.setDestinationAddress("789 Customer Lane, Los Angeles, CA 90210, United States");
        shipment1.setWeightKg(new BigDecimal("2.5"));
        shipment1.setDimensions("30x20x15");
        shipment1.setShippingCost(new BigDecimal("15.99"));
        shipment1.setEstimatedDeliveryDate(LocalDateTime.now().plusDays(3));
        shipment1.setCreatedAt(LocalDateTime.now().minusDays(1));
        shipment1.setUpdatedAt(LocalDateTime.now().minusDays(1));
        shipment1.setNotes("Fragile items - handle with care");
        shipment1.setCarrierTrackingUrl("https://tools.usps.com/go/TrackConfirmAction?tLabels=USPS123456789");
        shipment1.setInsuranceAmount(new BigDecimal("100.00"));
        shipment1.setSignatureRequired(true);
        
        // Sample Shipment 2 - International DHL
        Shipment shipment2 = new Shipment();
        shipment2.setOrderId("ORD-2025-002");
        shipment2.setCustomerId("CUST-002");
        shipment2.setTrackingNumber("DHL987654321");
        shipment2.setStatus(ShipmentStatus.PREPARING);
        shipment2.setCarrier(Carrier.DHL);
        shipment2.setOriginAddress("456 Business Park, London, SW1A 1AA, United Kingdom");
        shipment2.setDestinationAddress("321 Home Street, Paris, 75001, France");
        shipment2.setWeightKg(new BigDecimal("5.75"));
        shipment2.setDimensions("45x30x25");
        shipment2.setShippingCost(new BigDecimal("89.99"));
        shipment2.setEstimatedDeliveryDate(LocalDateTime.now().plusDays(7));
        shipment2.setCreatedAt(LocalDateTime.now());
        shipment2.setUpdatedAt(LocalDateTime.now());
        shipment2.setNotes("International shipment - customs documentation included");
        shipment2.setCarrierTrackingUrl("https://www.dhl.com/en/express/tracking.html?AWB=DHL987654321");
        shipment2.setInsuranceAmount(new BigDecimal("500.00"));
        shipment2.setSignatureRequired(false);
        
        // Sample Shipment 3 - FedEx Express
        Shipment shipment3 = new Shipment();
        shipment3.setOrderId("ORD-2025-003");
        shipment3.setCustomerId("CUST-003");
        shipment3.setTrackingNumber("FEDEX456789123");
        shipment3.setStatus(ShipmentStatus.DELIVERED);
        shipment3.setCarrier(Carrier.FEDEX);
        shipment3.setOriginAddress("789 Warehouse Blvd, Chicago, IL 60601, United States");
        shipment3.setDestinationAddress("654 Delivery Drive, Miami, FL 33101, United States");
        shipment3.setWeightKg(new BigDecimal("1.25"));
        shipment3.setDimensions("25x15x10");
        shipment3.setShippingCost(new BigDecimal("25.99"));
        shipment3.setEstimatedDeliveryDate(LocalDateTime.now().plusDays(2));
        shipment3.setActualDeliveryDate(LocalDateTime.now().minusDays(1));
        shipment3.setCreatedAt(LocalDateTime.now().minusDays(3));
        shipment3.setUpdatedAt(LocalDateTime.now().minusDays(1));
        shipment3.setNotes("Express delivery - time sensitive");
        shipment3.setCarrierTrackingUrl("https://www.fedex.com/fedextrack/?trknbr=FEDEX456789123");
        shipment3.setInsuranceAmount(new BigDecimal("75.00"));
        shipment3.setSignatureRequired(false);
        
        // Sample Shipment 4 - UPS Ground
        Shipment shipment4 = new Shipment();
        shipment4.setOrderId("ORD-2025-004");
        shipment4.setCustomerId("CUST-004");
        shipment4.setTrackingNumber("UPS789123456");
        shipment4.setStatus(ShipmentStatus.OUT_FOR_DELIVERY);
        shipment4.setCarrier(Carrier.UPS);
        shipment4.setOriginAddress("321 Distribution Center, Seattle, WA 98101, United States");
        shipment4.setDestinationAddress("987 Residential Road, Portland, OR 97201, United States");
        shipment4.setWeightKg(new BigDecimal("8.50"));
        shipment4.setDimensions("60x40x30");
        shipment4.setShippingCost(new BigDecimal("45.99"));
        shipment4.setEstimatedDeliveryDate(LocalDateTime.now().plusDays(1));
        shipment4.setCreatedAt(LocalDateTime.now().minusDays(2));
        shipment4.setUpdatedAt(LocalDateTime.now());
        shipment4.setNotes("Heavy package - use lift gate if needed");
        shipment4.setCarrierTrackingUrl("https://www.ups.com/track?loc=en_US&tracknum=UPS789123456");
        shipment4.setInsuranceAmount(new BigDecimal("200.00"));
        shipment4.setSignatureRequired(true);
        
        // Sample Shipment 5 - Royal Mail (UK)
        Shipment shipment5 = new Shipment();
        shipment5.setOrderId("ORD-2025-005");
        shipment5.setCustomerId("CUST-005");
        shipment5.setTrackingNumber("RM123456789");
        shipment5.setStatus(ShipmentStatus.PICKED_UP);
        shipment5.setCarrier(Carrier.ROYAL_MAIL);
        shipment5.setOriginAddress("123 High Street, Manchester, M1 1AA, United Kingdom");
        shipment5.setDestinationAddress("456 Queen's Road, Edinburgh, EH1 1AA, United Kingdom");
        shipment5.setWeightKg(new BigDecimal("3.25"));
        shipment5.setDimensions("35x25x20");
        shipment5.setShippingCost(new BigDecimal("32.99"));
        shipment5.setEstimatedDeliveryDate(LocalDateTime.now().plusDays(2));
        shipment5.setCreatedAt(LocalDateTime.now().minusDays(1));
        shipment5.setUpdatedAt(LocalDateTime.now());
        shipment5.setNotes("Standard delivery within UK");
        shipment5.setCarrierTrackingUrl("https://www.royalmail.com/track-your-item?trackingNumber=RM123456789");
        shipment5.setInsuranceAmount(new BigDecimal("150.00"));
        shipment5.setSignatureRequired(false);
        
        // Save all shipments
        shipmentRepository.save(shipment1);
        shipmentRepository.save(shipment2);
        shipmentRepository.save(shipment3);
        shipmentRepository.save(shipment4);
        shipmentRepository.save(shipment5);
        
        System.out.println("Sample shipping data initialized successfully!");
        System.out.println("Created " + shipmentRepository.count() + " sample shipments");
    }
} 