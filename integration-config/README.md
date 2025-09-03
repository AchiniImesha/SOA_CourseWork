# GlobalBooks Inc. - Integration Configuration

## Overview

This directory contains comprehensive integration configuration files for the GlobalBooks microservices architecture. These configurations define how services communicate, handle errors, and integrate with external systems.

## Configuration Files

### 1. `rabbitmq-integration.yml`
**Purpose**: Centralized RabbitMQ configuration for all microservices

**Key Features**:
- Connection pool settings
- Queue definitions with dead letter exchanges
- Message routing configuration
- Performance tuning parameters
- Monitoring and alerting setup

**Usage**:
```yaml
# Import in application.yml
spring:
  config:
    import: classpath:integration-config/rabbitmq-integration.yml
```

### 2. `service-discovery.yml`
**Purpose**: Service discovery and registration configuration

**Key Features**:
- Eureka service registry setup
- Service health checking
- Load balancing configuration
- Circuit breaker settings
- Service mesh configuration

**Usage**:
```yaml
# Enable service discovery
spring:
  cloud:
    discovery:
      enabled: true
```

### 3. `api-gateway.yml`
**Purpose**: API Gateway routing and security configuration

**Key Features**:
- Service routing rules
- Authentication and authorization
- Rate limiting configuration
- Circuit breaker patterns
- Fallback mechanisms

**Usage**:
```yaml
# Configure API Gateway routes
spring:
  cloud:
    gateway:
      routes:
        - id: orders-service
          uri: lb://orders-service
          predicates:
            - Path=/orders/**
```

### 4. `integration-overview.yml`
**Purpose**: High-level integration architecture and patterns

**Key Features**:
- Integration patterns (Request-Response, Publish-Subscribe)
- Message flow definitions
- Error handling strategies
- Monitoring and observability
- Performance configuration

## Integration Patterns

### 1. Request-Response Pattern
- **Use Case**: Synchronous communication between services
- **Implementation**: REST API calls
- **Examples**: Order validation, inventory checks

### 2. Publish-Subscribe Pattern
- **Use Case**: Asynchronous event broadcasting
- **Implementation**: RabbitMQ exchanges
- **Examples**: Order events, payment notifications

### 3. Saga Pattern
- **Use Case**: Distributed transaction management
- **Implementation**: Choreography-based coordination
- **Examples**: Order fulfillment, payment processing

### 4. Circuit Breaker Pattern
- **Use Case**: Fault tolerance and resilience
- **Implementation**: Resilience4j
- **Examples**: Service failure handling, fallback mechanisms

## Message Flow Configuration

### Order Processing Flow
```
Order Created → Validate Inventory → Process Payment → Create Shipping → Send Confirmation
```

### Payment Processing Flow
```
Payment Requested → Validate Data → Process Gateway → Update Order → Notify Shipping
```

### Shipping Processing Flow
```
Shipping Requested → Calculate Cost → Select Carrier → Create Shipment → Generate Tracking
```

## Error Handling Strategy

### Retry Policy
- **Max Attempts**: 3
- **Backoff Strategy**: Exponential
- **Initial Delay**: 1 second
- **Max Delay**: 10 seconds

### Dead Letter Queues
- **Enabled**: Yes
- **Naming Pattern**: `{service-name}-dlq`
- **Message TTL**: 24 hours
- **Max Length**: 10,000 messages

### Circuit Breaker
- **Failure Threshold**: 5 failures
- **Recovery Timeout**: 60 seconds
- **Half-Open State**: Enabled

## Security Configuration

### Authentication
- **Type**: OAuth2 with JWT
- **Provider**: Keycloak
- **Token Validation**: Centralized

### Authorization
- **Type**: Role-based access control
- **Enforcement**: Service level
- **Audit Logging**: Enabled

### Data Protection
- **Encryption**: At rest and in transit
- **Data Masking**: Sensitive data
- **Compliance**: GDPR, SOX

## Monitoring and Observability

### Metrics Collection
- **Business Metrics**: Order volume, payment success rates
- **Technical Metrics**: Response times, error rates
- **Infrastructure Metrics**: CPU, memory, disk usage

### Distributed Tracing
- **Implementation**: Sleuth + Zipkin
- **Sampling Rate**: 10%
- **Trace ID Propagation**: Enabled

### Health Checks
- **Endpoints**: `/actuator/health`
- **Dependencies**: Database, message broker, external services
- **Interval**: 30 seconds

## Performance Configuration

### Connection Pooling
- **Database**: HikariCP
- **Message Broker**: AMQP connection pool
- **HTTP Client**: Apache HTTP client

### Caching
- **Types**: Local cache, distributed cache
- **Strategies**: Write-through, write-behind, cache-aside

### Async Processing
- **Thread Pool**: Configurable
- **Queue Capacity**: 1,000 messages
- **Timeout**: 30 seconds

## Environment Configuration

### Development
- **Scaling**: Single instance
- **Monitoring**: Basic
- **Security**: Relaxed

### Staging
- **Scaling**: Multiple instances
- **Monitoring**: Enhanced
- **Security**: Production-like

### Production
- **Scaling**: Auto-scaling
- **Monitoring**: Comprehensive
- **Security**: Strict

## Usage Examples

### 1. Configure RabbitMQ Connection
```yaml
# application.yml
spring:
  rabbitmq:
    host: ${RABBITMQ_HOST:localhost}
    port: ${RABBITMQ_PORT:5672}
    username: ${RABBITMQ_USERNAME:guest}
    password: ${RABBITMQ_PASSWORD:guest}
```

### 2. Enable Service Discovery
```yaml
# application.yml
spring:
  cloud:
    discovery:
      enabled: true
eureka:
  client:
    service-url:
      defaultZone: http://localhost:8761/eureka/
```

### 3. Configure API Gateway
```yaml
# application.yml
spring:
  cloud:
    gateway:
      discovery:
        locator:
          enabled: true
      routes:
        - id: orders-service
          uri: lb://orders-service
          predicates:
            - Path=/orders/**
```

### 4. Enable Circuit Breaker
```yaml
# application.yml
resilience4j:
  circuitbreaker:
    instances:
      orders-service:
        failure-rate-threshold: 50
        wait-duration-in-open-state: 60000
        ring-buffer-size-in-half-open-state: 2
        ring-buffer-size-in-closed-state: 2
```

## Best Practices

### 1. Configuration Management
- Use environment variables for sensitive data
- Implement configuration validation
- Use profiles for different environments

### 2. Error Handling
- Implement comprehensive retry policies
- Use dead letter queues for failed messages
- Implement circuit breakers for fault tolerance

### 3. Monitoring
- Collect business and technical metrics
- Implement distributed tracing
- Set up alerting for critical issues

### 4. Security
- Use OAuth2 for authentication
- Implement role-based authorization
- Encrypt sensitive data

### 5. Performance
- Use connection pooling
- Implement caching strategies
- Configure async processing

## Troubleshooting

### Common Issues

#### 1. RabbitMQ Connection Failures
```bash
# Check RabbitMQ status
docker exec globalbooks-rabbitmq rabbitmq-diagnostics ping

# Check connection settings
echo $RABBITMQ_HOST
echo $RABBITMQ_PORT
echo $RABBITMQ_USERNAME
```

#### 2. Service Discovery Issues
```bash
# Check Eureka status
curl http://localhost:8761/eureka/status

# Check service registration
curl http://localhost:8761/eureka/apps
```

#### 3. Circuit Breaker Issues
```bash
# Check circuit breaker status
curl http://localhost:8080/actuator/health

# Check metrics
curl http://localhost:8080/actuator/metrics
```

### Debug Mode
```yaml
# Enable debug logging
logging:
  level:
    com.globalbooks: DEBUG
    org.springframework.cloud: DEBUG
    org.springframework.amqp: DEBUG
```

## Support

For integration configuration issues:
1. Check the configuration files for syntax errors
2. Verify environment variables are set correctly
3. Check service logs for detailed error messages
4. Use the troubleshooting section above
5. Contact the development team for assistance

## Conclusion

This integration configuration provides a robust foundation for the GlobalBooks microservices architecture. It ensures reliable communication, proper error handling, and comprehensive monitoring while maintaining security and performance standards. 