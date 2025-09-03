# GlobalBooks Inc. SOA Design Document

## Task 1: SOA Design Principles Applied (10 marks)

### 1.1 Service Decomposition Principles

#### **Service Autonomy Principle**
- Each service (Catalog, Orders, Payments, Shipping) operates independently
- Services have their own data stores and business logic
- No direct dependencies between service implementations
- Services can be developed, deployed, and scaled independently

#### **Service Loose Coupling Principle**
- Services communicate through well-defined interfaces (WSDL for SOAP, OpenAPI for REST)
- No shared database or shared memory between services
- Services are unaware of each other's internal implementation details
- Changes to one service don't require changes to others

#### **Service Abstraction Principle**
- Business logic is encapsulated within each service
- External clients only see the service interface, not implementation
- Services expose only necessary operations and hide complexity
- Clear separation between interface and implementation

#### **Service Reusability Principle**
- CatalogService can be used by multiple clients (web, mobile, partner systems)
- PaymentService can handle different payment types and providers
- Services are designed to be reusable across different business processes

#### **Service Statelessness Principle**
- Services don't maintain client state between requests
- Each request contains all necessary information
- Enables horizontal scaling and load balancing
- Improves reliability and fault tolerance

### 1.2 Service Granularity Analysis

#### **CatalogService** - Fine-grained service
- Focused on product catalog operations only
- Handles book metadata, pricing, availability
- Lightweight and fast response times

#### **OrdersService** - Medium-grained service
- Manages order lifecycle and business rules
- Coordinates with other services for order fulfillment
- Handles order validation and business logic

#### **PaymentsService** - Medium-grained service
- Payment processing and authorization
- Multiple payment provider integrations
- Financial transaction management

#### **ShippingService** - Medium-grained service
- Shipping calculations and carrier management
- Address validation and tracking
- Delivery scheduling and notifications

## Task 2: Benefits and Challenges Analysis (5 marks)

### 2.1 Key Benefits

#### **Scalability and Performance**
- Services can be scaled independently based on load
- CatalogService can handle high read traffic during promotions
- PaymentService can scale during peak shopping periods
- Improved response times through service optimization

#### **Technology Flexibility**
- Each service can use the most appropriate technology stack
- Java for SOAP services (legacy compatibility)
- Spring Boot for modern REST services
- Independent technology upgrades and migrations

#### **Fault Isolation**
- Failure in one service doesn't bring down the entire system
- Circuit breakers prevent cascade failures
- Independent monitoring and alerting
- Faster incident resolution and recovery

### 2.2 Primary Challenges

#### **Distributed System Complexity**
- Network latency between service calls
- Service discovery and load balancing
- Distributed transaction management
- Monitoring and debugging across services

#### **Data Consistency Management**
- Maintaining data consistency across multiple databases
- Handling eventual consistency scenarios
- Complex rollback and compensation logic
- Data synchronization challenges 