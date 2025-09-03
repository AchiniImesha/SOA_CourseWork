# Service Integration Strategy: PaymentsService and ShippingService

## 1. Integration Architecture Overview

### 1.1 Message Queue-Based Integration
The integration between OrdersService, PaymentsService, and ShippingService uses RabbitMQ as the message broker to enable:
- **Asynchronous Processing**: Non-blocking order processing
- **Reliable Message Delivery**: Guaranteed message delivery with acknowledgments
- **Scalability**: Independent scaling of services
- **Fault Tolerance**: Message persistence and retry mechanisms
- **Loose Coupling**: Services communicate through message queues

### 1.2 Integration Flow
```
OrdersService → Payment Queue → PaymentsService → Payment Result Queue → OrdersService
OrdersService → Shipping Queue → ShippingService → Shipping Result Queue → OrdersService
```

## 2. RabbitMQ Configuration

### 2.1 RabbitMQ Docker Compose
```yaml
# docker-compose.yml
version: '3.8'
services:
  rabbitmq:
    image: rabbitmq:3.11-management
    container_name: globalbooks-rabbitmq
    ports:
      - "5672:5672"      # AMQP protocol
      - "15672:15672"    # Management UI
    environment:
      RABBITMQ_DEFAULT_USER: admin
      RABBITMQ_DEFAULT_PASS: admin123
      RABBITMQ_DEFAULT_VHOST: /
    volumes:
      - rabbitmq_data:/var/lib/rabbitmq
      - ./rabbitmq-config/rabbitmq.conf:/etc/rabbitmq/rabbitmq.conf
    networks:
      - globalbooks-network

  payments-service:
    build: ./payments-service
    container_name: globalbooks-payments
    ports:
      - "8082:8080"
    environment:
      SPRING_PROFILES_ACTIVE: docker
      RABBITMQ_HOST: rabbitmq
      RABBITMQ_PORT: 5672
      RABBITMQ_USERNAME: admin
      RABBITMQ_PASSWORD: admin123
    depends_on:
      - rabbitmq
    networks:
      - globalbooks-network

  shipping-service:
    build: ./shipping-service
    container_name: globalbooks-shipping
    ports:
      - "8083:8080"
    environment:
      SPRING_PROFILES_ACTIVE: docker
      RABBITMQ_HOST: rabbitmq
      RABBITMQ_PORT: 5672
      RABBITMQ_USERNAME: admin
      RABBITMQ_PASSWORD: admin123
    depends_on:
      - rabbitmq
    networks:
      - globalbooks-network

volumes:
  rabbitmq_data:

networks:
  globalbooks-network:
    driver: bridge
```

### 2.2 RabbitMQ Configuration File
```conf
# rabbitmq-config/rabbitmq.conf
# Enable management plugin
management.load_definitions = /etc/rabbitmq/definitions.json

# Enable delayed message exchange plugin
plugins.expand.dir = /opt/rabbitmq/plugins
plugins.expand.dir.expand = true

# Enable federation plugin for multi-datacenter setup
plugins.federation = true

# Enable shovel plugin for reliable message transfer
plugins.shovel = true

# Memory and disk thresholds
vm_memory_high_watermark.relative = 0.6
disk_free_limit.relative = 2.0

# Message persistence
persistent_queues = true
persistent_exchanges = true

# Connection limits
max_connections = 1000
max_connections_per_user = 100

# Heartbeat settings
heartbeat = 60
```

### 2.3 Queue Definitions
```json
# rabbitmq-config/definitions.json
{
  "exchanges": [
    {
      "name": "globalbooks.orders",
      "vhost": "/",
      "type": "topic",
      "durable": true,
      "auto_delete": false,
      "internal": false,
      "arguments": {}
    },
    {
      "name": "globalbooks.payments",
      "vhost": "/",
      "type": "topic",
      "durable": true,
      "auto_delete": false,
      "internal": false,
      "arguments": {}
    },
    {
      "name": "globalbooks.shipping",
      "vhost": "/",
      "type": "topic",
      "durable": true,
      "auto_delete": false,
      "internal": false,
      "arguments": {}
    },
    {
      "name": "globalbooks.dlx",
      "vhost": "/",
      "type": "direct",
      "durable": true,
      "auto_delete": false,
      "internal": false,
      "arguments": {}
    }
  ],
  "queues": [
    {
      "name": "payment.processing",
      "vhost": "/",
      "durable": true,
      "auto_delete": false,
      "arguments": {
        "x-dead-letter-exchange": "globalbooks.dlx",
        "x-dead-letter-routing-key": "payment.failed",
        "x-message-ttl": 300000
      }
    },
    {
      "name": "payment.results",
      "vhost": "/",
      "durable": true,
      "auto_delete": false,
      "arguments": {}
    },
    {
      "name": "shipping.processing",
      "vhost": "/",
      "durable": true,
      "auto_delete": false,
      "arguments": {
        "x-dead-letter-exchange": "globalbooks.dlx",
        "x-dead-letter-routing-key": "shipping.failed",
        "x-message-ttl": 600000
      }
    },
    {
      "name": "shipping.results",
      "vhost": "/",
      "durable": true,
      "auto_delete": false,
      "arguments": {}
    },
    {
      "name": "dlq.payment.failed",
      "vhost": "/",
      "durable": true,
      "auto_delete": false,
      "arguments": {}
    },
    {
      "name": "dlq.shipping.failed",
      "vhost": "/",
      "durable": true,
      "auto_delete": false,
      "arguments": {}
    }
  ],
  "bindings": [
    {
      "source": "globalbooks.orders",
      "vhost": "/",
      "destination": "payment.processing",
      "destination_type": "queue",
      "routing_key": "order.payment.required",
      "arguments": {}
    },
    {
      "source": "globalbooks.orders",
      "vhost": "/",
      "destination": "shipping.processing",
      "destination_type": "queue",
      "routing_key": "order.shipping.required",
      "arguments": {}
    },
    {
      "source": "globalbooks.payments",
      "vhost": "/",
      "destination": "payment.results",
      "destination_type": "queue",
      "routing_key": "payment.processed",
      "arguments": {}
    },
    {
      "source": "globalbooks.shipping",
      "vhost": "/",
      "destination": "shipping.results",
      "destination_type": "queue",
      "routing_key": "shipping.processed",
      "arguments": {}
    },
    {
      "source": "globalbooks.dlx",
      "vhost": "/",
      "destination": "dlq.payment.failed",
      "destination_type": "queue",
      "routing_key": "payment.failed",
      "arguments": {}
    },
    {
      "source": "globalbooks.dlx",
      "vhost": "/",
      "destination": "dlq.shipping.failed",
      "destination_type": "queue",
      "routing_key": "shipping.failed",
      "arguments": {}
    }
  ]
}
```

## 3. Message Producers (OrdersService)

### 3.1 Payment Message Producer
```java
// OrdersService - PaymentMessageProducer.java
package com.globalbooks.orders.messaging;

import com.globalbooks.orders.dto.PaymentMessage;
import com.globalbooks.orders.dto.OrderMessage;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class PaymentMessageProducer {
    
    private static final Logger logger = LoggerFactory.getLogger(PaymentMessageProducer.class);
    
    @Autowired
    private RabbitTemplate rabbitTemplate;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    private static final String EXCHANGE_NAME = "globalbooks.orders";
    private static final String PAYMENT_ROUTING_KEY = "order.payment.required";
    
    public void sendPaymentRequest(OrderMessage orderMessage) {
        try {
            PaymentMessage paymentMessage = PaymentMessage.builder()
                .orderId(orderMessage.getOrderId())
                .customerId(orderMessage.getCustomerId())
                .amount(orderMessage.getTotalAmount())
                .paymentMethod(orderMessage.getPaymentMethod())
                .paymentDetails(orderMessage.getPaymentDetails())
                .timestamp(System.currentTimeMillis())
                .build();
            
            String messageJson = objectMapper.writeValueAsString(paymentMessage);
            
            rabbitTemplate.convertAndSend(EXCHANGE_NAME, PAYMENT_ROUTING_KEY, messageJson);
            
            logger.info("Payment request sent for order: {}, amount: {}", 
                       orderMessage.getOrderId(), orderMessage.getTotalAmount());
            
        } catch (Exception e) {
            logger.error("Failed to send payment request for order: {}", 
                        orderMessage.getOrderId(), e);
            throw new RuntimeException("Payment message sending failed", e);
        }
    }
}
```

### 3.2 Shipping Message Producer
```java
// OrdersService - ShippingMessageProducer.java
package com.globalbooks.orders.messaging;

import com.globalbooks.orders.dto.ShippingMessage;
import com.globalbooks.orders.dto.OrderMessage;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class ShippingMessageProducer {
    
    private static final Logger logger = LoggerFactory.getLogger(ShippingMessageProducer.class);
    
    @Autowired
    private RabbitTemplate rabbitTemplate;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    private static final String EXCHANGE_NAME = "globalbooks.orders";
    private static final String SHIPPING_ROUTING_KEY = "order.shipping.required";
    
    public void sendShippingRequest(OrderMessage orderMessage) {
        try {
            ShippingMessage shippingMessage = ShippingMessage.builder()
                .orderId(orderMessage.getOrderId())
                .customerId(orderMessage.getCustomerId())
                .customerName(orderMessage.getCustomerName())
                .shippingAddress(orderMessage.getShippingAddress())
                .items(orderMessage.getItems())
                .specialInstructions(orderMessage.getSpecialInstructions())
                .timestamp(System.currentTimeMillis())
                .build();
            
            String messageJson = objectMapper.writeValueAsString(shippingMessage);
            
            rabbitTemplate.convertAndSend(EXCHANGE_NAME, SHIPPING_ROUTING_KEY, messageJson);
            
            logger.info("Shipping request sent for order: {}", orderMessage.getOrderId());
            
        } catch (Exception e) {
            logger.error("Failed to send shipping request for order: {}", 
                        orderMessage.getOrderId(), e);
            throw new RuntimeException("Shipping message sending failed", e);
        }
    }
}
```

### 3.3 Message DTOs
```java
// PaymentMessage.java
package com.globalbooks.orders.dto;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.util.Map;

@Data
@Builder
public class PaymentMessage {
    private String orderId;
    private String customerId;
    private BigDecimal amount;
    private String paymentMethod;
    private Map<String, Object> paymentDetails;
    private long timestamp;
}

// ShippingMessage.java
package com.globalbooks.orders.dto;

import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class ShippingMessage {
    private String orderId;
    private String customerId;
    private String customerName;
    private Address shippingAddress;
    private List<OrderItem> items;
    private String specialInstructions;
    private long timestamp;
}

// OrderMessage.java
package com.globalbooks.orders.dto;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
@Builder
public class OrderMessage {
    private String orderId;
    private String customerId;
    private String customerName;
    private String customerEmail;
    private Address shippingAddress;
    private Address billingAddress;
    private List<OrderItem> items;
    private BigDecimal totalAmount;
    private String paymentMethod;
    private Map<String, Object> paymentDetails;
    private String specialInstructions;
}
```

## 4. Message Consumers (PaymentsService)

### 4.1 Payment Message Consumer
```java
// PaymentsService - PaymentMessageConsumer.java
package com.globalbooks.payments.messaging;

import com.globalbooks.payments.dto.PaymentMessage;
import com.globalbooks.payments.dto.PaymentResult;
import com.globalbooks.payments.service.PaymentService;
import com.globalbooks.payments.messaging.PaymentResultProducer;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class PaymentMessageConsumer {
    
    private static final Logger logger = LoggerFactory.getLogger(PaymentMessageConsumer.class);
    
    @Autowired
    private PaymentService paymentService;
    
    @Autowired
    private PaymentResultProducer resultProducer;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @RabbitListener(queues = "payment.processing")
    public void processPaymentMessage(String messageJson) {
        try {
            logger.info("Received payment message: {}", messageJson);
            
            PaymentMessage paymentMessage = objectMapper.readValue(messageJson, PaymentMessage.class);
            
            // Process payment
            PaymentResult result = paymentService.processPayment(paymentMessage);
            
            // Send result back
            resultProducer.sendPaymentResult(result);
            
            logger.info("Payment processed successfully for order: {}, result: {}", 
                       paymentMessage.getOrderId(), result.getStatus());
            
        } catch (Exception e) {
            logger.error("Failed to process payment message: {}", messageJson, e);
            
            // Send failure result
            PaymentResult failureResult = PaymentResult.builder()
                .orderId(extractOrderId(messageJson))
                .status("FAILED")
                .errorMessage(e.getMessage())
                .timestamp(System.currentTimeMillis())
                .build();
            
            resultProducer.sendPaymentResult(failureResult);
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

### 4.2 Payment Result Producer
```java
// PaymentsService - PaymentResultProducer.java
package com.globalbooks.payments.messaging;

import com.globalbooks.payments.dto.PaymentResult;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class PaymentResultProducer {
    
    private static final Logger logger = LoggerFactory.getLogger(PaymentResultProducer.class);
    
    @Autowired
    private RabbitTemplate rabbitTemplate;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    private static final String EXCHANGE_NAME = "globalbooks.payments";
    private static final String RESULT_ROUTING_KEY = "payment.processed";
    
    public void sendPaymentResult(PaymentResult result) {
        try {
            String messageJson = objectMapper.writeValueAsString(result);
            
            rabbitTemplate.convertAndSend(EXCHANGE_NAME, RESULT_ROUTING_KEY, messageJson);
            
            logger.info("Payment result sent for order: {}, status: {}", 
                       result.getOrderId(), result.getStatus());
            
        } catch (Exception e) {
            logger.error("Failed to send payment result for order: {}", 
                        result.getOrderId(), e);
            throw new RuntimeException("Payment result sending failed", e);
        }
    }
}
```

## 5. Message Consumers (ShippingService)

### 5.1 Shipping Message Consumer
```java
// ShippingService - ShippingMessageConsumer.java
package com.globalbooks.shipping.messaging;

import com.globalbooks.shipping.dto.ShippingMessage;
import com.globalbooks.shipping.dto.ShippingResult;
import com.globalbooks.shipping.service.ShippingService;
import com.globalbooks.shipping.messaging.ShippingResultProducer;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class ShippingMessageConsumer {
    
    private static final Logger logger = LoggerFactory.getLogger(ShippingMessageConsumer.class);
    
    @Autowired
    private ShippingService shippingService;
    
    @Autowired
    private ShippingResultProducer resultProducer;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @RabbitListener(queues = "shipping.processing")
    public void processShippingMessage(String messageJson) {
        try {
            logger.info("Received shipping message: {}", messageJson);
            
            ShippingMessage shippingMessage = objectMapper.readValue(messageJson, ShippingMessage.class);
            
            // Process shipping
            ShippingResult result = shippingService.createShipment(shippingMessage);
            
            // Send result back
            resultProducer.sendShippingResult(result);
            
            logger.info("Shipping processed successfully for order: {}, tracking: {}", 
                       shippingMessage.getOrderId(), result.getTrackingNumber());
            
        } catch (Exception e) {
            logger.error("Failed to process shipping message: {}", messageJson, e);
            
            // Send failure result
            ShippingResult failureResult = ShippingResult.builder()
                .orderId(extractOrderId(messageJson))
                .status("FAILED")
                .errorMessage(e.getMessage())
                .timestamp(System.currentTimeMillis())
                .build();
            
            resultProducer.sendShippingResult(failureResult);
        }
    }
    
    private String extractOrderId(String messageJson) {
        try {
            ShippingMessage message = objectMapper.readValue(messageJson, ShippingMessage.class);
            return message.getOrderId();
        } catch (Exception e) {
            return "UNKNOWN";
        }
    }
}
```

### 5.2 Shipping Result Producer
```java
// ShippingService - ShippingResultProducer.java
package com.globalbooks.shipping.messaging;

import com.globalbooks.shipping.dto.ShippingResult;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class ShippingResultProducer {
    
    private static final Logger logger = LoggerFactory.getLogger(ShippingResultProducer.class);
    
    @Autowired
    private RabbitTemplate rabbitTemplate;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    private static final String EXCHANGE_NAME = "globalbooks.shipping";
    private static final String RESULT_ROUTING_KEY = "shipping.processed";
    
    public void sendShippingResult(ShippingResult result) {
        try {
            String messageJson = objectMapper.writeValueAsString(result);
            
            rabbitTemplate.convertAndSend(EXCHANGE_NAME, RESULT_ROUTING_KEY, messageJson);
            
            logger.info("Shipping result sent for order: {}, status: {}", 
                       result.getOrderId(), result.getStatus());
            
        } catch (Exception e) {
            logger.error("Failed to send shipping result for order: {}", 
                        result.getOrderId(), e);
            throw new RuntimeException("Shipping result sending failed", e);
        }
    }
}
```

## 6. Result Message Consumers (OrdersService)

### 6.1 Payment Result Consumer
```java
// OrdersService - PaymentResultConsumer.java
package com.globalbooks.orders.messaging;

import com.globalbooks.orders.dto.PaymentResult;
import com.globalbooks.orders.service.OrderService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class PaymentResultConsumer {
    
    private static final Logger logger = LoggerFactory.getLogger(PaymentResultConsumer.class);
    
    @Autowired
    private OrderService orderService;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @RabbitListener(queues = "payment.results")
    public void processPaymentResult(String messageJson) {
        try {
            logger.info("Received payment result: {}", messageJson);
            
            PaymentResult result = objectMapper.readValue(messageJson, PaymentResult.class);
            
            // Update order status based on payment result
            if ("SUCCESS".equals(result.getStatus())) {
                orderService.updateOrderStatus(result.getOrderId(), "PAYMENT_CONFIRMED");
                logger.info("Order payment confirmed: {}", result.getOrderId());
            } else {
                orderService.updateOrderStatus(result.getOrderId(), "PAYMENT_FAILED");
                logger.warn("Order payment failed: {}, reason: {}", 
                           result.getOrderId(), result.getErrorMessage());
            }
            
        } catch (Exception e) {
            logger.error("Failed to process payment result: {}", messageJson, e);
        }
    }
}
```

### 6.2 Shipping Result Consumer
```java
// OrdersService - ShippingResultConsumer.java
package com.globalbooks.orders.messaging;

import com.globalbooks.orders.dto.ShippingResult;
import com.globalbooks.orders.service.OrderService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class ShippingResultConsumer {
    
    private static final Logger logger = LoggerFactory.getLogger(ShippingResultConsumer.class);
    
    @Autowired
    private OrderService orderService;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @RabbitListener(queues = "shipping.results")
    public void processShippingResult(String messageJson) {
        try {
            logger.info("Received shipping result: {}", messageJson);
            
            ShippingResult result = objectMapper.readValue(messageJson, ShippingResult.class);
            
            // Update order status based on shipping result
            if ("SUCCESS".equals(result.getStatus())) {
                orderService.updateOrderStatus(result.getOrderId(), "SHIPPED");
                orderService.updateTrackingNumber(result.getOrderId(), result.getTrackingNumber());
                logger.info("Order shipped: {}, tracking: {}", 
                           result.getOrderId(), result.getTrackingNumber());
            } else {
                orderService.updateOrderStatus(result.getOrderId(), "SHIPPING_FAILED");
                logger.warn("Order shipping failed: {}, reason: {}", 
                           result.getOrderId(), result.getErrorMessage());
            }
            
        } catch (Exception e) {
            logger.error("Failed to process shipping result: {}", messageJson, e);
        }
    }
}
```

## 7. Configuration and Properties

### 7.1 RabbitMQ Configuration
```java
// RabbitMQConfig.java
package com.globalbooks.orders.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {
    
    @Bean
    public Jackson2JsonMessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }
    
    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(messageConverter());
        template.setConfirmCallback((correlationData, ack, cause) -> {
            if (!ack) {
                // Handle message send failure
                System.err.println("Message send failed: " + cause);
            }
        });
        return template;
    }
    
    @Bean
    public Queue paymentProcessingQueue() {
        return QueueBuilder.durable("payment.processing")
                .withArgument("x-dead-letter-exchange", "globalbooks.dlx")
                .withArgument("x-dead-letter-routing-key", "payment.failed")
                .withArgument("x-message-ttl", 300000) // 5 minutes
                .build();
    }
    
    @Bean
    public Queue shippingProcessingQueue() {
        return QueueBuilder.durable("shipping.processing")
                .withArgument("x-dead-letter-exchange", "globalbooks.dlx")
                .withArgument("x-dead-letter-routing-key", "shipping.failed")
                .withArgument("x-message-ttl", 600000) // 10 minutes
                .build();
    }
}
```

### 7.2 Application Properties
```properties
# application.properties
# RabbitMQ Configuration
spring.rabbitmq.host=localhost
spring.rabbitmq.port=5672
spring.rabbitmq.username=admin
spring.rabbitmq.password=admin123
spring.rabbitmq.virtual-host=/

# Message Queue Settings
spring.rabbitmq.listener.simple.acknowledge-mode=manual
spring.rabbitmq.listener.simple.retry.enabled=true
spring.rabbitmq.listener.simple.retry.initial-interval=1000
spring.rabbitmq.listener.simple.retry.max-attempts=3
spring.rabbitmq.listener.simple.retry.multiplier=2.0

# Publisher Confirms
spring.rabbitmq.publisher-confirm-type=correlated
spring.rabbitmq.publisher-returns=true

# Connection Pool
spring.rabbitmq.connection-timeout=60000
spring.rabbitmq.requested-heart-beat=60
```

## 8. Monitoring and Health Checks

### 8.1 Queue Monitoring
```java
// QueueHealthIndicator.java
package com.globalbooks.orders.health;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

@Component
public class QueueHealthIndicator implements HealthIndicator {
    
    private final RabbitTemplate rabbitTemplate;
    
    public QueueHealthIndicator(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }
    
    @Override
    public Health health() {
        try {
            // Check if we can connect to RabbitMQ
            rabbitTemplate.execute(channel -> {
                channel.queueDeclarePassive("payment.processing");
                return true;
            });
            
            return Health.up()
                    .withDetail("rabbitmq", "Connected")
                    .withDetail("queues", "Available")
                    .build();
                    
        } catch (Exception e) {
            return Health.down()
                    .withDetail("rabbitmq", "Connection failed")
                    .withDetail("error", e.getMessage())
                    .build();
        }
    }
}
```

### 8.2 Message Metrics
```java
// MessageMetrics.java
package com.globalbooks.orders.metrics;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Component;

@Component
public class MessageMetrics {
    
    private final Counter paymentMessagesSent;
    private final Counter paymentMessagesReceived;
    private final Counter shippingMessagesSent;
    private final Counter shippingMessagesReceived;
    
    public MessageMetrics(MeterRegistry registry) {
        this.paymentMessagesSent = Counter.builder("messages.payment.sent")
                .description("Number of payment messages sent")
                .register(registry);
                
        this.paymentMessagesReceived = Counter.builder("messages.payment.received")
                .description("Number of payment messages received")
                .register(registry);
                
        this.shippingMessagesSent = Counter.builder("messages.shipping.sent")
                .description("Number of shipping messages sent")
                .register(registry);
                
        this.shippingMessagesReceived = Counter.builder("messages.shipping.received")
                .description("Number of shipping messages received")
                .register(registry);
    }
    
    public void incrementPaymentMessagesSent() {
        paymentMessagesSent.increment();
    }
    
    public void incrementPaymentMessagesReceived() {
        paymentMessagesReceived.increment();
    }
    
    public void incrementShippingMessagesSent() {
        shippingMessagesSent.increment();
    }
    
    public void incrementShippingMessagesReceived() {
        shippingMessagesReceived.increment();
    }
}
```

## 9. Key Benefits of This Integration

### 9.1 Asynchronous Processing
- **Non-blocking Operations**: Orders can be processed without waiting for payment/shipping
- **Improved Performance**: Faster response times for order creation
- **Better User Experience**: Immediate order confirmation

### 9.2 Scalability
- **Independent Scaling**: Each service can scale independently
- **Load Distribution**: Message queues handle traffic spikes
- **Resource Optimization**: Efficient resource utilization

### 9.3 Reliability
- **Message Persistence**: Messages survive service restarts
- **Retry Mechanisms**: Automatic retry for failed operations
- **Dead Letter Queues**: Failed messages are captured for analysis

### 9.4 Fault Tolerance
- **Service Isolation**: One service failure doesn't affect others
- **Graceful Degradation**: Partial functionality during outages
- **Recovery Mechanisms**: Automatic recovery from failures 