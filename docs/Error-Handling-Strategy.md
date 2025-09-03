# Error Handling and Dead-Letter Routing Strategy

## 1. Error Handling Overview

### 1.1 Multi-Layer Error Handling Strategy
The GlobalBooks microservices architecture implements a comprehensive error handling strategy across multiple layers:
- **Application Layer**: Business logic error handling
- **Service Layer**: Service-to-service communication error handling
- **Message Queue Layer**: Asynchronous message processing error handling
- **Infrastructure Layer**: System-level error handling

### 1.2 Error Categories
- **Business Logic Errors**: Invalid data, business rule violations
- **Technical Errors**: Network failures, service unavailability
- **Data Errors**: Validation failures, data corruption
- **Infrastructure Errors**: Database failures, message queue issues

## 2. Dead-Letter Queue (DLQ) Architecture

### 2.1 DLQ Configuration
```yaml
# Dead Letter Exchange and Queues
exchanges:
  - name: "globalbooks.dlx"
    type: "direct"
    durable: true
    description: "Dead Letter Exchange for failed messages"

queues:
  - name: "dlq.payment.failed"
    durable: true
    arguments:
      x-dead-letter-exchange: "globalbooks.dlx"
      x-dead-letter-routing-key: "payment.failed"
      
  - name: "dlq.shipping.failed"
    durable: true
    arguments:
      x-dead-letter-exchange: "globalbooks.dlx"
      x-dead-letter-routing-key: "shipping.failed"
      
  - name: "dlq.order.failed"
    durable: true
    arguments:
      x-dead-letter-exchange: "globalbooks.dlx"
      x-dead-letter-routing-key: "order.failed"
```

### 2.2 DLQ Routing Rules
```java
// DeadLetterRoutingConfig.java
package com.globalbooks.common.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DeadLetterRoutingConfig {
    
    @Bean
    public DirectExchange deadLetterExchange() {
        return new DirectExchange("globalbooks.dlx");
    }
    
    @Bean
    public Queue paymentDeadLetterQueue() {
        return QueueBuilder.durable("dlq.payment.failed")
                .withArgument("x-dead-letter-exchange", "globalbooks.dlx")
                .withArgument("x-dead-letter-routing-key", "payment.failed")
                .build();
    }
    
    @Bean
    public Queue shippingDeadLetterQueue() {
        return QueueBuilder.durable("dlq.shipping.failed")
                .withArgument("x-dead-letter-exchange", "globalbooks.dlx")
                .withArgument("x-dead-letter-routing-key", "shipping.failed")
                .build();
    }
    
    @Bean
    public Queue orderDeadLetterQueue() {
        return QueueBuilder.durable("dlq.order.failed")
                .withArgument("x-dead-letter-exchange", "globalbooks.dlx")
                .withArgument("x-dead-letter-routing-key", "order.failed")
                .build();
    }
    
    @Bean
    public Binding paymentDeadLetterBinding() {
        return BindingBuilder.bind(paymentDeadLetterQueue())
                .to(deadLetterExchange())
                .with("payment.failed");
    }
    
    @Bean
    public Binding shippingDeadLetterBinding() {
        return BindingBuilder.bind(shippingDeadLetterQueue())
                .to(deadLetterExchange())
                .with("shipping.failed");
    }
    
    @Bean
    public Binding orderDeadLetterBinding() {
        return BindingBuilder.bind(orderDeadLetterQueue())
                .to(deadLetterExchange())
                .with("order.failed");
    }
}
```

## 3. Message Processing Error Handling

### 3.1 Retry Policy Configuration
```java
// RetryPolicyConfig.java
package com.globalbooks.common.config;

import org.springframework.amqp.rabbit.config.RetryInterceptorBuilder;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.retry.RejectAndDontRequeueRecoverer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.retry.interceptor.RetryOperationsInterceptor;

@Configuration
public class RetryPolicyConfig {
    
    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(
            ConnectionFactory connectionFactory) {
        
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setAdviceChain(retryInterceptor());
        return factory;
    }
    
    @Bean
    public RetryOperationsInterceptor retryInterceptor() {
        return RetryInterceptorBuilder.stateless()
                .maxAttempts(3)
                .backOffOptions(1000, 2.0, 10000)
                .recoverer(new RejectAndDontRequeueRecoverer())
                .build();
    }
}
```

### 3.2 Message Consumer with Error Handling
```java
// PaymentMessageConsumerWithErrorHandling.java
package com.globalbooks.payments.messaging;

import com.globalbooks.payments.dto.PaymentMessage;
import com.globalbooks.payments.dto.PaymentResult;
import com.globalbooks.payments.service.PaymentService;
import com.globalbooks.payments.messaging.PaymentResultProducer;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;

@Component
public class PaymentMessageConsumerWithErrorHandling {
    
    private static final Logger logger = LoggerFactory.getLogger(PaymentMessageConsumerWithErrorHandling.class);
    
    @Autowired
    private PaymentService paymentService;
    
    @Autowired
    private PaymentResultProducer resultProducer;
    
    @Autowired
    private RabbitTemplate rabbitTemplate;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @RabbitListener(queues = "payment.processing")
    public void processPaymentMessage(Message message) {
        String messageJson = new String(message.getBody());
        String orderId = extractOrderId(messageJson);
        
        try {
            logger.info("Processing payment message for order: {}", orderId);
            
            PaymentMessage paymentMessage = objectMapper.readValue(messageJson, PaymentMessage.class);
            
            // Validate message
            validatePaymentMessage(paymentMessage);
            
            // Process payment
            PaymentResult result = paymentService.processPayment(paymentMessage);
            
            // Send result back
            resultProducer.sendPaymentResult(result);
            
            logger.info("Payment processed successfully for order: {}", orderId);
            
        } catch (ValidationException e) {
            logger.error("Validation error for order {}: {}", orderId, e.getMessage());
            handleValidationError(orderId, e.getMessage(), message);
            
        } catch (BusinessException e) {
            logger.error("Business error for order {}: {}", orderId, e.getMessage());
            handleBusinessError(orderId, e.getMessage(), message);
            
        } catch (TechnicalException e) {
            logger.error("Technical error for order {}: {}", orderId, e.getMessage());
            handleTechnicalError(orderId, e.getMessage(), message);
            
        } catch (Exception e) {
            logger.error("Unexpected error for order {}: {}", orderId, e.getMessage(), e);
            handleUnexpectedError(orderId, e.getMessage(), message);
        }
    }
    
    private void validatePaymentMessage(PaymentMessage message) throws ValidationException {
        if (message.getOrderId() == null || message.getOrderId().trim().isEmpty()) {
            throw new ValidationException("Order ID is required");
        }
        if (message.getAmount() == null || message.getAmount().compareTo(java.math.BigDecimal.ZERO) <= 0) {
            throw new ValidationException("Invalid amount");
        }
        if (message.getPaymentMethod() == null || message.getPaymentMethod().trim().isEmpty()) {
            throw new ValidationException("Payment method is required");
        }
    }
    
    private void handleValidationError(String orderId, String errorMessage, Message originalMessage) {
        // Send to DLQ immediately for validation errors
        sendToDeadLetterQueue(originalMessage, "payment.validation.failed", errorMessage);
        
        // Send failure result
        PaymentResult failureResult = PaymentResult.builder()
                .orderId(orderId)
                .status("FAILED")
                .errorMessage("Validation failed: " + errorMessage)
                .errorType("VALIDATION_ERROR")
                .timestamp(System.currentTimeMillis())
                .build();
        
        resultProducer.sendPaymentResult(failureResult);
    }
    
    private void handleBusinessError(String orderId, String errorMessage, Message originalMessage) {
        // Send to DLQ for business errors
        sendToDeadLetterQueue(originalMessage, "payment.business.failed", errorMessage);
        
        // Send failure result
        PaymentResult failureResult = PaymentResult.builder()
                .orderId(orderId)
                .status("FAILED")
                .errorMessage("Business rule violation: " + errorMessage)
                .errorType("BUSINESS_ERROR")
                .timestamp(System.currentTimeMillis())
                .build();
        
        resultProducer.sendPaymentResult(failureResult);
    }
    
    private void handleTechnicalError(String orderId, String errorMessage, Message originalMessage) {
        // For technical errors, we might want to retry
        // This will be handled by the retry interceptor
        throw new AmqpRejectAndDontRequeueException("Technical error: " + errorMessage);
    }
    
    private void handleUnexpectedError(String orderId, String errorMessage, Message originalMessage) {
        // Send to DLQ for unexpected errors
        sendToDeadLetterQueue(originalMessage, "payment.unexpected.failed", errorMessage);
        
        // Send failure result
        PaymentResult failureResult = PaymentResult.builder()
                .orderId(orderId)
                .status("FAILED")
                .errorMessage("Unexpected error: " + errorMessage)
                .errorType("UNEXPECTED_ERROR")
                .timestamp(System.currentTimeMillis())
                .build();
        
        resultProducer.sendPaymentResult(failureResult);
    }
    
    private void sendToDeadLetterQueue(Message originalMessage, String routingKey, String reason) {
        try {
            // Add error information to message headers
            originalMessage.getMessageProperties().getHeaders().put("x-error-reason", reason);
            originalMessage.getMessageProperties().getHeaders().put("x-error-timestamp", System.currentTimeMillis());
            originalMessage.getMessageProperties().getHeaders().put("x-failed-queue", "payment.processing");
            
            // Send to dead letter exchange
            rabbitTemplate.send("globalbooks.dlx", routingKey, originalMessage);
            
            logger.info("Message sent to DLQ with routing key: {}, reason: {}", routingKey, reason);
            
        } catch (Exception e) {
            logger.error("Failed to send message to DLQ: {}", e.getMessage(), e);
        }
    }
    
    private String extractOrderId(String messageJson) {
        try {
            PaymentMessage message = objectMapper.readValue(messageJson, PaymentMessage.class);
            return message.getOrderId();
        } catch (Exception e) {
            return "UNKNOWN";
        }
    }
}
```

## 4. Dead Letter Queue Processing

### 4.1 DLQ Message Processor
```java
// DeadLetterQueueProcessor.java
package com.globalbooks.common.messaging;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.core.Message;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.Map;

@Component
public class DeadLetterQueueProcessor {
    
    private static final Logger logger = LoggerFactory.getLogger(DeadLetterQueueProcessor.class);
    
    @Autowired
    private ErrorNotificationService errorNotificationService;
    
    @Autowired
    private ErrorAnalysisService errorAnalysisService;
    
    @RabbitListener(queues = "dlq.payment.failed")
    public void processPaymentDLQ(Message message) {
        processDeadLetterMessage(message, "payment");
    }
    
    @RabbitListener(queues = "dlq.shipping.failed")
    public void processShippingDLQ(Message message) {
        processDeadLetterMessage(message, "shipping");
    }
    
    @RabbitListener(queues = "dlq.order.failed")
    public void processOrderDLQ(Message message) {
        processDeadLetterMessage(message, "order");
    }
    
    private void processDeadLetterMessage(Message message, String serviceType) {
        try {
            Map<String, Object> headers = message.getMessageProperties().getHeaders();
            String errorReason = (String) headers.get("x-error-reason");
            Long errorTimestamp = (Long) headers.get("x-error-timestamp");
            String failedQueue = (String) headers.get("x-failed-queue");
            
            logger.warn("Processing DLQ message for service: {}, reason: {}, failed queue: {}", 
                       serviceType, errorReason, failedQueue);
            
            // Analyze the error
            ErrorAnalysis analysis = errorAnalysisService.analyzeError(
                serviceType, errorReason, message.getBody(), headers);
            
            // Send notification if needed
            if (analysis.isCritical()) {
                errorNotificationService.sendCriticalErrorNotification(analysis);
            }
            
            // Log for monitoring
            logger.error("DLQ Message Details - Service: {}, Reason: {}, Body: {}, Headers: {}", 
                        serviceType, errorReason, new String(message.getBody()), headers);
            
            // Attempt recovery if possible
            if (analysis.isRecoverable()) {
                attemptRecovery(analysis, message);
            }
            
        } catch (Exception e) {
            logger.error("Error processing DLQ message: {}", e.getMessage(), e);
        }
    }
    
    private void attemptRecovery(ErrorAnalysis analysis, Message message) {
        try {
            logger.info("Attempting recovery for error: {}", analysis.getErrorId());
            
            // Implement recovery logic based on error type
            switch (analysis.getErrorType()) {
                case "VALIDATION_ERROR":
                    // Fix validation issues and reprocess
                    handleValidationRecovery(analysis, message);
                    break;
                case "BUSINESS_ERROR":
                    // Handle business rule violations
                    handleBusinessRecovery(analysis, message);
                    break;
                case "TECHNICAL_ERROR":
                    // Retry with exponential backoff
                    handleTechnicalRecovery(analysis, message);
                    break;
                default:
                    logger.warn("No recovery strategy for error type: {}", analysis.getErrorType());
            }
            
        } catch (Exception e) {
            logger.error("Recovery attempt failed: {}", e.getMessage(), e);
        }
    }
    
    private void handleValidationRecovery(ErrorAnalysis analysis, Message message) {
        // Implement validation error recovery
        logger.info("Handling validation error recovery for: {}", analysis.getErrorId());
    }
    
    private void handleBusinessRecovery(ErrorAnalysis analysis, Message message) {
        // Implement business error recovery
        logger.info("Handling business error recovery for: {}", analysis.getErrorId());
    }
    
    private void handleTechnicalRecovery(ErrorAnalysis analysis, Message message) {
        // Implement technical error recovery
        logger.info("Handling technical error recovery for: {}", analysis.getErrorId());
    }
}
```

## 5. Error Analysis and Monitoring

### 5.1 Error Analysis Service
```java
// ErrorAnalysisService.java
package com.globalbooks.common.service;

import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.Map;
import java.util.UUID;

@Service
public class ErrorAnalysisService {
    
    private static final Logger logger = LoggerFactory.getLogger(ErrorAnalysisService.class);
    
    public ErrorAnalysis analyzeError(String serviceType, String errorReason, 
                                    byte[] messageBody, Map<String, Object> headers) {
        
        ErrorAnalysis analysis = new ErrorAnalysis();
        analysis.setErrorId(UUID.randomUUID().toString());
        analysis.setServiceType(serviceType);
        analysis.setErrorReason(errorReason);
        analysis.setTimestamp(System.currentTimeMillis());
        analysis.setMessageBody(new String(messageBody));
        analysis.setHeaders(headers);
        
        // Determine error type
        if (errorReason.contains("validation") || errorReason.contains("Validation")) {
            analysis.setErrorType("VALIDATION_ERROR");
            analysis.setRecoverable(true);
            analysis.setCritical(false);
        } else if (errorReason.contains("business") || errorReason.contains("Business")) {
            analysis.setErrorType("BUSINESS_ERROR");
            analysis.setRecoverable(false);
            analysis.setCritical(true);
        } else if (errorReason.contains("technical") || errorReason.contains("Technical")) {
            analysis.setErrorType("TECHNICAL_ERROR");
            analysis.setRecoverable(true);
            analysis.setCritical(false);
        } else {
            analysis.setErrorType("UNKNOWN_ERROR");
            analysis.setRecoverable(false);
            analysis.setCritical(true);
        }
        
        // Analyze frequency and patterns
        analyzeErrorPatterns(analysis);
        
        return analysis;
    }
    
    private void analyzeErrorPatterns(ErrorAnalysis analysis) {
        // Implement pattern analysis logic
        // This could include checking error frequency, time patterns, etc.
        logger.debug("Analyzing error patterns for: {}", analysis.getErrorId());
    }
}
```

### 5.2 Error Notification Service
```java
// ErrorNotificationService.java
package com.globalbooks.common.service;

import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class ErrorNotificationService {
    
    private static final Logger logger = LoggerFactory.getLogger(ErrorNotificationService.class);
    
    public void sendCriticalErrorNotification(ErrorAnalysis analysis) {
        try {
            logger.warn("Sending critical error notification for: {}", analysis.getErrorId());
            
            // Send email notification
            sendEmailNotification(analysis);
            
            // Send Slack notification
            sendSlackNotification(analysis);
            
            // Send SMS notification for critical errors
            if (analysis.isCritical()) {
                sendSMSNotification(analysis);
            }
            
        } catch (Exception e) {
            logger.error("Failed to send error notification: {}", e.getMessage(), e);
        }
    }
    
    private void sendEmailNotification(ErrorAnalysis analysis) {
        // Implement email notification logic
        logger.info("Email notification sent for error: {}", analysis.getErrorId());
    }
    
    private void sendSlackNotification(ErrorAnalysis analysis) {
        // Implement Slack notification logic
        logger.info("Slack notification sent for error: {}", analysis.getErrorId());
    }
    
    private void sendSMSNotification(ErrorAnalysis analysis) {
        // Implement SMS notification logic
        logger.info("SMS notification sent for critical error: {}", analysis.getErrorId());
    }
}
```

## 6. Circuit Breaker Pattern

### 6.1 Circuit Breaker Configuration
```java
// CircuitBreakerConfig.java
package com.globalbooks.common.config;

import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.timelimiter.TimeLimiterConfig;
import org.springframework.cloud.circuitbreaker.resilience4j.Resilience4jCircuitBreakerFactory;
import org.springframework.cloud.circuitbreaker.resilience4j.Resilience4jConfigBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.time.Duration;

@Configuration
public class CircuitBreakerConfig {
    
    @Bean
    public Resilience4jCircuitBreakerFactory circuitBreakerFactory() {
        CircuitBreakerConfig circuitBreakerConfig = CircuitBreakerConfig.custom()
                .failureRateThreshold(50)
                .waitDurationInOpenState(Duration.ofSeconds(60))
                .slidingWindowSize(2)
                .build();
        
        TimeLimiterConfig timeLimiterConfig = TimeLimiterConfig.custom()
                .timeoutDuration(Duration.ofSeconds(4))
                .build();
        
        return new Resilience4jCircuitBreakerFactory(
                new Resilience4jConfigBuilder("default")
                        .circuitBreakerConfig(circuitBreakerConfig)
                        .timeLimiterConfig(timeLimiterConfig)
                        .build());
    }
}
```

### 6.2 Circuit Breaker Usage
```java
// PaymentServiceWithCircuitBreaker.java
package com.globalbooks.payments.service;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class PaymentServiceWithCircuitBreaker {
    
    private static final Logger logger = LoggerFactory.getLogger(PaymentServiceWithCircuitBreaker.class);
    
    @Autowired
    private ExternalPaymentGateway paymentGateway;
    
    @CircuitBreaker(name = "paymentGateway", fallbackMethod = "paymentFallback")
    public PaymentResult processPayment(PaymentMessage paymentMessage) {
        try {
            return paymentGateway.processPayment(paymentMessage);
        } catch (Exception e) {
            logger.error("Payment gateway error: {}", e.getMessage(), e);
            throw e;
        }
    }
    
    public PaymentResult paymentFallback(PaymentMessage paymentMessage, Exception e) {
        logger.warn("Payment fallback triggered for order: {}, error: {}", 
                   paymentMessage.getOrderId(), e.getMessage());
        
        // Implement fallback logic
        return PaymentResult.builder()
                .orderId(paymentMessage.getOrderId())
                .status("PENDING")
                .message("Payment processing delayed due to gateway issues")
                .timestamp(System.currentTimeMillis())
                .build();
    }
}
```

## 7. Error Recovery Strategies

### 7.1 Automatic Retry with Exponential Backoff
```java
// RetryService.java
package com.globalbooks.common.service;

import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.concurrent.TimeUnit;

@Service
public class RetryService {
    
    private static final Logger logger = LoggerFactory.getLogger(RetryService.class);
    
    public <T> T executeWithRetry(RetryableOperation<T> operation, int maxRetries) {
        int attempt = 0;
        Exception lastException = null;
        
        while (attempt < maxRetries) {
            try {
                return operation.execute();
            } catch (Exception e) {
                lastException = e;
                attempt++;
                
                if (attempt < maxRetries) {
                    long delay = calculateDelay(attempt);
                    logger.warn("Operation failed, attempt {}/{}, retrying in {} ms: {}", 
                               attempt, maxRetries, delay, e.getMessage());
                    
                    try {
                        TimeUnit.MILLISECONDS.sleep(delay);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        throw new RuntimeException("Retry interrupted", ie);
                    }
                }
            }
        }
        
        logger.error("Operation failed after {} attempts", maxRetries, lastException);
        throw new RuntimeException("Operation failed after " + maxRetries + " attempts", lastException);
    }
    
    private long calculateDelay(int attempt) {
        // Exponential backoff: 1s, 2s, 4s, 8s, 16s
        return Math.min(1000L * (1L << (attempt - 1)), 30000L);
    }
    
    @FunctionalInterface
    public interface RetryableOperation<T> {
        T execute() throws Exception;
    }
}
```

### 7.2 Manual Recovery Interface
```java
// ManualRecoveryController.java
package com.globalbooks.common.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping("/api/recovery")
public class ManualRecoveryController {
    
    private static final Logger logger = LoggerFactory.getLogger(ManualRecoveryController.class);
    
    @Autowired
    private DeadLetterQueueProcessor dlqProcessor;
    
    @PostMapping("/retry/{messageId}")
    public ResponseEntity<String> retryMessage(@PathVariable String messageId) {
        try {
            logger.info("Manual retry requested for message: {}", messageId);
            
            // Implement retry logic
            boolean success = dlqProcessor.retryMessage(messageId);
            
            if (success) {
                return ResponseEntity.ok("Message retry initiated successfully");
            } else {
                return ResponseEntity.badRequest().body("Message retry failed");
            }
            
        } catch (Exception e) {
            logger.error("Manual retry failed for message: {}", messageId, e);
            return ResponseEntity.internalServerError().body("Retry failed: " + e.getMessage());
        }
    }
    
    @PostMapping("/discard/{messageId}")
    public ResponseEntity<String> discardMessage(@PathVariable String messageId) {
        try {
            logger.info("Message discard requested for message: {}", messageId);
            
            // Implement discard logic
            dlqProcessor.discardMessage(messageId);
            
            return ResponseEntity.ok("Message discarded successfully");
            
        } catch (Exception e) {
            logger.error("Message discard failed for message: {}", messageId, e);
            return ResponseEntity.internalServerError().body("Discard failed: " + e.getMessage());
        }
    }
}
```

## 8. Monitoring and Alerting

### 8.1 Error Metrics Collection
```java
// ErrorMetricsCollector.java
package com.globalbooks.common.metrics;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Autowired;

@Component
public class ErrorMetricsCollector {
    
    private final Counter totalErrors;
    private final Counter validationErrors;
    private final Counter businessErrors;
    private final Counter technicalErrors;
    private final Counter dlqMessages;
    
    public ErrorMetricsCollector(MeterRegistry registry) {
        this.totalErrors = Counter.builder("errors.total")
                .description("Total number of errors")
                .register(registry);
                
        this.validationErrors = Counter.builder("errors.validation")
                .description("Number of validation errors")
                .register(registry);
                
        this.businessErrors = Counter.builder("errors.business")
                .description("Number of business errors")
                .register(registry);
                
        this.technicalErrors = Counter.builder("errors.technical")
                .description("Number of technical errors")
                .register(registry);
                
        this.dlqMessages = Counter.builder("dlq.messages")
                .description("Number of messages in dead letter queues")
                .register(registry);
    }
    
    public void incrementTotalErrors() {
        totalErrors.increment();
    }
    
    public void incrementValidationErrors() {
        validationErrors.increment();
    }
    
    public void incrementBusinessErrors() {
        businessErrors.increment();
    }
    
    public void incrementTechnicalErrors() {
        technicalErrors.increment();
    }
    
    public void incrementDLQMessages() {
        dlqMessages.increment();
    }
}
```

### 8.2 Health Check Endpoints
```java
// HealthCheckController.java
package com.globalbooks.common.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import java.util.Map;
import java.util.HashMap;

@RestController
@RequestMapping("/api/health")
public class HealthCheckController {
    
    @Autowired
    private RabbitTemplate rabbitTemplate;
    
    @GetMapping("/queues")
    public ResponseEntity<Map<String, Object>> checkQueueHealth() {
        Map<String, Object> health = new HashMap<>();
        
        try {
            // Check main queues
            health.put("payment.processing", checkQueueHealth("payment.processing"));
            health.put("shipping.processing", checkQueueHealth("shipping.processing"));
            
            // Check DLQs
            health.put("dlq.payment.failed", checkQueueHealth("dlq.payment.failed"));
            health.put("dlq.shipping.failed", checkQueueHealth("dlq.shipping.failed"));
            
            health.put("status", "healthy");
            return ResponseEntity.ok(health);
            
        } catch (Exception e) {
            health.put("status", "unhealthy");
            health.put("error", e.getMessage());
            return ResponseEntity.status(503).body(health);
        }
    }
    
    private Map<String, Object> checkQueueHealth(String queueName) {
        Map<String, Object> queueHealth = new HashMap<>();
        
        try {
            // Get queue message count
            Long messageCount = rabbitTemplate.execute(channel -> 
                channel.messageCount(queueName));
            
            queueHealth.put("messageCount", messageCount);
            queueHealth.put("status", "healthy");
            
        } catch (Exception e) {
            queueHealth.put("status", "unhealthy");
            queueHealth.put("error", e.getMessage());
        }
        
        return queueHealth;
    }
}
```

## 9. Key Benefits of This Strategy

### 9.1 Reliability
- **Message Persistence**: No message loss during failures
- **Automatic Retry**: Built-in retry mechanisms
- **Graceful Degradation**: Service continues operating during partial failures

### 9.2 Observability
- **Error Tracking**: Comprehensive error logging and monitoring
- **Performance Metrics**: Error rates and response time tracking
- **Alerting**: Proactive notification of critical issues

### 9.3 Maintainability
- **Centralized Error Handling**: Consistent error handling across services
- **Easy Debugging**: Clear error categorization and logging
- **Recovery Mechanisms**: Automated and manual recovery options

### 9.4 Scalability
- **Asynchronous Processing**: Non-blocking error handling
- **Resource Isolation**: Error handling doesn't affect main processing
- **Load Distribution**: Errors are distributed across multiple queues 