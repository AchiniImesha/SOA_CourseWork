package com.globalbooks.payments.service;

import com.globalbooks.payments.dto.ProcessPaymentRequest;
import com.globalbooks.payments.dto.PaymentResponse;
import com.globalbooks.payments.entity.Payment;
import com.globalbooks.payments.entity.PaymentMethod;
import com.globalbooks.payments.entity.PaymentStatus;
import com.globalbooks.payments.repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class PaymentServiceImpl implements PaymentService {
    
    @Autowired
    private PaymentRepository paymentRepository;
    
    @Override
    public PaymentResponse processPayment(ProcessPaymentRequest request) {
        try {
            // Simulate payment processing
            boolean paymentSuccessful = simulatePaymentProcessing(request);
            
            Payment payment = new Payment();
            payment.setOrderId(request.getOrderId());
            payment.setCustomerId(request.getCustomerId());
            payment.setAmount(request.getAmount());
            payment.setMethod(PaymentMethod.valueOf(request.getPaymentMethod().toUpperCase()));
            payment.setTransactionId(UUID.randomUUID().toString());
            
            if (paymentSuccessful) {
                payment.setStatus(PaymentStatus.COMPLETED);
                payment.setProcessedAt(LocalDateTime.now());
            } else {
                payment.setStatus(PaymentStatus.FAILED);
                payment.setFailureReason("Payment processing failed");
            }
            
            Payment savedPayment = paymentRepository.save(payment);
            
            return createPaymentResponse(savedPayment, paymentSuccessful ? "Payment processed successfully" : "Payment failed");
            
        } catch (Exception e) {
            PaymentResponse response = new PaymentResponse();
            response.setSuccess(false);
            response.setMessage("Error processing payment: " + e.getMessage());
            return response;
        }
    }
    
    @Override
    public PaymentResponse getPaymentById(Long id) {
        return paymentRepository.findById(id)
                .map(payment -> createPaymentResponse(payment, "Payment found"))
                .orElseGet(() -> {
                    PaymentResponse response = new PaymentResponse();
                    response.setSuccess(false);
                    response.setMessage("Payment not found");
                    return response;
                });
    }
    
    @Override
    public PaymentResponse getPaymentByOrderId(String orderId) {
        return paymentRepository.findByOrderId(orderId)
                .map(payment -> createPaymentResponse(payment, "Payment found"))
                .orElseGet(() -> {
                    PaymentResponse response = new PaymentResponse();
                    response.setSuccess(false);
                    response.setMessage("Payment not found for order: " + orderId);
                    return response;
                });
    }
    
    @Override
    public List<PaymentResponse> getPaymentsByCustomerId(String customerId) {
        return paymentRepository.findByCustomerId(customerId)
                .stream()
                .map(payment -> createPaymentResponse(payment, "Payment found"))
                .collect(Collectors.toList());
    }
    
    @Override
    public PaymentResponse refundPayment(Long paymentId) {
        return paymentRepository.findById(paymentId)
                .map(payment -> {
                    if (payment.getStatus() == PaymentStatus.COMPLETED) {
                        payment.setStatus(PaymentStatus.REFUNDED);
                        payment.setProcessedAt(LocalDateTime.now());
                        Payment savedPayment = paymentRepository.save(payment);
                        return createPaymentResponse(savedPayment, "Payment refunded successfully");
                    } else {
                        PaymentResponse response = new PaymentResponse();
                        response.setSuccess(false);
                        response.setMessage("Payment cannot be refunded. Current status: " + payment.getStatus());
                        return response;
                    }
                })
                .orElseGet(() -> {
                    PaymentResponse response = new PaymentResponse();
                    response.setSuccess(false);
                    response.setMessage("Payment not found");
                    return response;
                });
    }
    
    @Override
    public List<PaymentResponse> getAllPayments() {
        return paymentRepository.findAll()
                .stream()
                .map(payment -> createPaymentResponse(payment, "Payment found"))
                .collect(Collectors.toList());
    }
    
    private PaymentResponse createPaymentResponse(Payment payment, String message) {
        PaymentResponse response = new PaymentResponse();
        response.setId(payment.getId());
        response.setOrderId(payment.getOrderId());
        response.setCustomerId(payment.getCustomerId());
        response.setAmount(payment.getAmount());
        response.setStatus(payment.getStatus().toString());
        response.setPaymentMethod(payment.getMethod().toString());
        response.setTransactionId(payment.getTransactionId());
        response.setCreatedAt(payment.getCreatedAt());
        response.setProcessedAt(payment.getProcessedAt());
        response.setMessage(message);
        response.setSuccess(true);
        return response;
    }
    
    private boolean simulatePaymentProcessing(ProcessPaymentRequest request) {
        // Simple simulation - in real world, this would integrate with payment gateways
        // For demo purposes, we'll make payments with amounts > 1000 fail
        return request.getAmount().compareTo(java.math.BigDecimal.valueOf(1000)) <= 0;
    }
} 