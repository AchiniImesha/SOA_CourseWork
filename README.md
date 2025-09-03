# GlobalBooks Inc. SOA & Microservices Project

## Project Overview
This project demonstrates the migration of GlobalBooks Inc.'s legacy monolithic order-processing system to a Service-Oriented Architecture (SOA) with four autonomous services: Catalog, Orders, Payments, and Shipping.

## Learning Outcomes Covered
- **ILO1**: Describe SOA to structure web-based system
- **ILO2**: Explain WS* services  
- **ILO3**: Apply REST architecture
- **ILO4**: Implement microservices in cloud environments

## Architecture Components

### Services
1. **CatalogService** - Java SOAP WAR with WSDL interface
2. **OrdersService** - Spring Boot REST API
3. **PaymentsService** - Spring Boot microservice
4. **ShippingService** - Spring Boot microservice

### Integration & Orchestration
- **BPEL Engine** - Apache ODE for workflow orchestration
- **Message Queue** - RabbitMQ for asynchronous communication
- **Service Registry** - UDDI for service discovery

### Security
- **WS-Security** - UsernameToken for SOAP services
- **OAuth2** - JWT tokens for REST services

## Project Structure
```
GlobalBooks-SOA/
├── design-artifacts/          # SOA design docs, WSDL, UDDI entries
├── catalog-service/           # Java SOAP WAR service
├── orders-service/            # Spring Boot REST service
├── payments-service/          # Spring Boot microservice
├── shipping-service/          # Spring Boot microservice
├── bpel-processes/            # BPEL workflow definitions
├── integration-config/        # RabbitMQ, ESB configurations
├── security-config/           # WS-Security, OAuth2 configs
├── governance/                # Versioning, SLA, deprecation policies
├── test-suites/               # SOAP UI, Postman, test scripts
├── deployment/                # Cloud deployment configs
└── docs/                      # Documentation and reports
```

## Prerequisites
- Java 11+
- Maven 3.6+
- Node.js 16+
- Docker & Docker Compose
- Apache ODE (BPEL Engine)
- RabbitMQ

## Quick Start
1. Clone the repository
2. Run `docker-compose up` to start infrastructure services
3. Deploy services using provided scripts
4. Run test suites to verify functionality

## Assessment Components
- **Design Artifacts**: SOA design doc, WSDL files, UDDI entries, governance policy
- **Source Code**: All four microservices with proper interfaces
- **Configuration**: Security, integration, and deployment configs
- **Test Suites**: SOAP UI, Postman, BPEL testing
- **Reflective Report**: Trade-off analysis
- **Viva Demo**: Step-by-step demonstration plan

## Marking Scheme
Total: 100 marks covering 16 tasks from SOA principles to cloud deployment. 