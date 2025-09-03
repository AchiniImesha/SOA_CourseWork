package com.globalbooks.payments.service;

import com.globalbooks.payments.dto.ProcessPaymentRequest;
import com.globalbooks.payments.dto.PaymentResponse;

import java.util.List;

/**
 * Service interface for payment operations
 * 
 * @author GlobalBooks Inc.
 * @version 1.0
 */
public interface PaymentService {
    
    /**
     * Process a payment request
     * 
     * @param request the payment request
     * @return payment response
     */
    PaymentResponse processPayment(ProcessPaymentRequest request);
    
    /**
     * Get payment by ID
     * 
     * @param id payment ID
     * @return payment response
     */
    PaymentResponse getPaymentById(Long id);
    
    /**
     * Get payment by order ID
     * 
     * @param orderId order ID
     * @return payment response
     */
    PaymentResponse getPaymentByOrderId(String orderId);
    
    /**
     * Get all payments for a customer
     * 
     * @param customerId customer ID
     * @return list of payment responses
     */
    List<PaymentResponse> getPaymentsByCustomerId(String customerId);
    
    /**
     * Refund a payment
     * 
     * @param paymentId payment ID
     * @return payment response
     */
    PaymentResponse refundPayment(Long paymentId);
    
    /**
     * Get all payments
     * 
     * @return list of payment responses
     */
    List<PaymentResponse> getAllPayments();
} 