package com.globalbooks.payments.config;

import com.globalbooks.payments.entity.Payment;
import com.globalbooks.payments.entity.PaymentMethod;
import com.globalbooks.payments.entity.PaymentStatus;
import com.globalbooks.payments.repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Component
public class DataInitializer implements CommandLineRunner {
    
    @Autowired
    private PaymentRepository paymentRepository;
    
    @Override
    public void run(String... args) throws Exception {
        // Clear existing data
        paymentRepository.deleteAll();
        
        // Create sample payments
        createSamplePayments();
        
        System.out.println("Sample payment data initialized!");
    }
    
    private void createSamplePayments() {
        // Sample payment 1 - Successful
        Payment payment1 = new Payment();
        payment1.setOrderId("ORD-001");
        payment1.setCustomerId("CUST-001");
        payment1.setAmount(new BigDecimal("99.99"));
        payment1.setStatus(PaymentStatus.COMPLETED);
        payment1.setMethod(PaymentMethod.CREDIT_CARD);
        payment1.setTransactionId("TXN-001");
        payment1.setCreatedAt(LocalDateTime.now().minusHours(2));
        payment1.setProcessedAt(LocalDateTime.now().minusHours(2));
        paymentRepository.save(payment1);
        
        // Sample payment 2 - Failed
        Payment payment2 = new Payment();
        payment2.setOrderId("ORD-002");
        payment2.setCustomerId("CUST-002");
        payment2.setAmount(new BigDecimal("1500.00"));
        payment2.setStatus(PaymentStatus.FAILED);
        payment2.setMethod(PaymentMethod.DEBIT_CARD);
        payment2.setTransactionId("TXN-002");
        payment2.setCreatedAt(LocalDateTime.now().minusHours(1));
        payment2.setFailureReason("Insufficient funds");
        paymentRepository.save(payment2);
        
        // Sample payment 3 - Pending
        Payment payment3 = new Payment();
        payment3.setOrderId("ORD-003");
        payment3.setCustomerId("CUST-003");
        payment3.setAmount(new BigDecimal("299.99"));
        payment3.setStatus(PaymentStatus.PENDING);
        payment3.setMethod(PaymentMethod.PAYPAL);
        payment3.setTransactionId("TXN-003");
        payment3.setCreatedAt(LocalDateTime.now().minusMinutes(30));
        paymentRepository.save(payment3);
    }
} 