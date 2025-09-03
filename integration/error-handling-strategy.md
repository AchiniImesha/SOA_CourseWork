# Error Handling and Dead Letter Routing Strategy

## Task 11: Error Handling and Dead Letter Routing Strategy (3 marks)

### 1. Overview

This document outlines the comprehensive error handling and dead letter routing strategy implemented for the GlobalBooks microservices architecture. The strategy ensures reliable message processing, proper error handling, and graceful degradation when services encounter failures.

### 2. Error Handling Architecture

#### 2.1 Multi-Layer Error Handling

**Service Layer Errors:**
- Input validation errors (400 Bad Request)
- Business logic errors (422 Unprocessable Entity)
- Authentication/Authorization errors (401/403)
- Service unavailability errors (503 Service Unavailable)

**Integration Layer Errors:**
- Message format errors
- Routing errors
- Timeout errors
- Connection failures

**Infrastructure Layer Errors:**
- Database connection failures
- Queue connection failures
- Network timeouts
- Resource exhaustion

#### 2.2 Error Classification

**Transient Errors (Retryable):**
- Network timeouts
- Temporary service unavailability
- Database connection issues
- Queue connection problems

**Permanent Errors (Non-Retryable):**
- Invalid message format
- Authentication failures
- Authorization violations
- Business rule violations

**System Errors (Critical):**
- Service crashes
- Database corruption
- Queue corruption
- Resource exhaustion

### 3. Dead Letter Queue (DLQ) Strategy

#### 3.1 DLQ Configuration

**Primary DLQs:**
- `payment-dlq`: Failed payment processing messages
- `shipping-dlq`: Failed shipping calculation messages
- `order-dlq`: Failed order processing messages
- `catalog-dlq`: Failed catalog service messages

**DLQ Properties:**
```yaml
dead-letter-exchange: {service-name}-dlx
dead-letter-routing-key: {service-name}-failed
message-ttl: 86400000  # 24 hours
max-length: 10000
overflow: drop-head
```

#### 3.2 DLQ Routing Rules

**Payment Service DLQ:**
- Failed payment processing
- Invalid payment data
- Payment gateway timeouts
- Insufficient funds errors

**Shipping Service DLQ:**
- Failed shipping calculations
- Invalid address data
- Shipping provider timeouts
- Rate calculation errors

**Order Service DLQ:**
- Failed order creation
- Invalid order data
- Inventory check failures
- Customer validation errors

### 4. Retry Strategy

#### 4.1 Exponential Backoff

**Retry Configuration:**
```yaml
retry:
  enabled: true
  max-attempts: 3
  initial-interval: 1000ms
  multiplier: 2.0
  max-interval: 10000ms
```

**Retry Scenarios:**
- Network timeouts: 3 retries with exponential backoff
- Service unavailability: 3 retries with 5-second intervals
- Database deadlocks: 2 retries with immediate retry
- Queue connection issues: 3 retries with exponential backoff

#### 4.2 Circuit Breaker Pattern

**Circuit Breaker Configuration:**
```yaml
circuit-breaker:
  enabled: true
  failure-threshold: 5
  recovery-timeout: 60000ms
  half-open-state: true
```

**States:**
- **Closed**: Normal operation, requests pass through
- **Open**: Service is failing, requests are rejected
- **Half-Open**: Testing if service has recovered

### 5. Message Processing Error Handling

#### 5.1 Producer Error Handling

**Publisher Confirms:**
```yaml
publisher-confirm-type: correlated
publisher-returns: true
mandatory: true
```

**Error Scenarios:**
- **Message Rejected**: Route to DLQ with rejection reason
- **Queue Full**: Implement backpressure, retry with delay
- **Connection Lost**: Reconnect and resend message

#### 5.2 Consumer Error Handling

**Acknowledgment Modes:**
```yaml
acknowledge-mode: manual
prefetch: 10
concurrency: 5
max-concurrency: 20
```

**Error Scenarios:**
- **Processing Failure**: Negative acknowledgment, route to DLQ
- **Message Format Error**: Reject message, log error
- **Business Logic Error**: Acknowledge message, log error
- **System Error**: Negative acknowledgment, retry processing

### 6. Error Recovery Mechanisms

#### 6.1 Automatic Recovery

**Service Restart:**
- Health check failures trigger automatic restart
- Circuit breaker timeouts trigger service recovery
- Database connection pool exhaustion triggers reconnection

**Message Reprocessing:**
- Failed messages are automatically retried
- Dead letter messages can be manually reprocessed
- Corrupted messages are logged and discarded

#### 6.2 Manual Recovery

**DLQ Message Inspection:**
- Failed messages are stored with error context
- Error details include timestamp, error code, and stack trace
- Messages can be manually reviewed and reprocessed

**Service Recovery:**
- Manual service restart for critical failures
- Database recovery procedures for data corruption
- Queue cleanup for message buildup

### 7. Monitoring and Alerting

#### 7.1 Error Metrics

**Key Metrics:**
- Error rate per service
- DLQ message count
- Retry attempt count
- Circuit breaker state changes
- Message processing latency

**Alerting Thresholds:**
- Error rate > 5% for 5 minutes
- DLQ message count > 100
- Circuit breaker open for > 10 minutes
- Message processing latency > 30 seconds

#### 7.2 Error Logging

**Log Levels:**
- **ERROR**: System failures, service crashes
- **WARN**: Business rule violations, retry attempts
- **INFO**: Normal operations, successful processing
- **DEBUG**: Detailed processing information

**Log Format:**
```json
{
  "timestamp": "2025-08-31T21:45:00",
  "level": "ERROR",
  "service": "PaymentService",
  "operation": "processPayment",
  "errorCode": "PAYMENT_GATEWAY_TIMEOUT",
  "errorMessage": "Payment gateway timeout after 30 seconds",
  "retryCount": 2,
  "maxRetries": 3,
  "correlationId": "uuid-12345",
  "messageId": "msg-67890"
}
```

### 8. Implementation Examples

#### 8.1 RabbitMQ Consumer Error Handling

```java
@RabbitListener(queues = "payment-requests")
public void processPayment(Message message, Channel channel) {
    try {
        PaymentRequest request = objectMapper.readValue(message.getBody(), PaymentRequest.class);
        PaymentResponse response = paymentService.processPayment(request);
        
        // Send success response
        sendPaymentResponse(response);
        
        // Acknowledge message
        channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
        
    } catch (JsonProcessingException e) {
        // Message format error - reject and route to DLQ
        log.error("Invalid message format: {}", e.getMessage());
        channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);
        
    } catch (PaymentProcessingException e) {
        // Business logic error - acknowledge and log
        log.warn("Payment processing failed: {}", e.getMessage());
        channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
        
    } catch (Exception e) {
        // System error - negative acknowledgment for retry
        log.error("Unexpected error: {}", e.getMessage());
        channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, true);
    }
}
```

#### 8.2 Circuit Breaker Implementation

```java
@CircuitBreaker(name = "paymentService", fallbackMethod = "paymentFallback")
public PaymentResponse processPayment(PaymentRequest request) {
    return paymentGateway.processPayment(request);
}

public PaymentResponse paymentFallback(PaymentRequest request, Exception e) {
    log.warn("Payment service fallback triggered: {}", e.getMessage());
    
    // Store payment request for later processing
    deadLetterService.storeFailedPayment(request, e);
    
    // Return fallback response
    return PaymentResponse.builder()
        .status("PENDING")
        .message("Payment processing delayed due to service unavailability")
        .build();
}
```

### 9. Best Practices

#### 9.1 Error Handling

- Always log errors with sufficient context
- Implement proper error codes and messages
- Use structured logging for better analysis
- Implement graceful degradation for non-critical services

#### 9.2 Dead Letter Queues

- Set appropriate TTL for DLQ messages
- Implement DLQ monitoring and alerting
- Provide tools for DLQ message inspection
- Implement DLQ message reprocessing capabilities

#### 9.3 Retry Logic

- Use exponential backoff for retries
- Implement maximum retry limits
- Log retry attempts for debugging
- Consider different retry strategies for different error types

#### 9.4 Circuit Breakers

- Set appropriate failure thresholds
- Implement proper recovery timeouts
- Monitor circuit breaker state changes
- Provide fallback mechanisms for open circuits

This comprehensive error handling and dead letter routing strategy ensures the reliability and resilience of the GlobalBooks microservices architecture, providing proper error recovery mechanisms and maintaining system stability under various failure scenarios. 