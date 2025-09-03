# Payments Service

A Spring Boot microservice for handling payment processing in the GlobalBooks e-commerce platform.

## Features

- Process payments with various payment methods
- Support for credit cards, debit cards, PayPal, and more
- Payment status tracking (PENDING, PROCESSING, COMPLETED, FAILED, CANCELLED, REFUNDED)
- RESTful API endpoints
- H2 in-memory database for development
- Comprehensive error handling
- Sample data initialization

## Technology Stack

- **Java 11**
- **Spring Boot 2.7.0**
- **Spring Data JPA**
- **H2 Database**
- **Maven**
- **Lombok**

## Getting Started

### Prerequisites

- Java 11 or higher
- Maven 3.6 or higher

### Running the Service

1. **Navigate to the payments-service directory:**
   ```bash
   cd payments-service
   ```

2. **Build the project:**
   ```bash
   mvn clean install
   ```

3. **Run the service:**
   ```bash
   mvn spring-boot:run
   ```

The service will start on **http://localhost:8082**

### Alternative: Run with JAR

1. **Build and package:**
   ```bash
   mvn clean package
   ```

2. **Run the JAR:**
   ```bash
   java -jar target/payments-service-1.0.0.jar
   ```

## API Endpoints

### Base URL: `http://localhost:8082/payments`

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/health` | Health check |
| GET | `/` | Get all payments |
| GET | `/{id}` | Get payment by ID |
| GET | `/order/{orderId}` | Get payment by order ID |
| GET | `/customer/{customerId}` | Get payments by customer ID |
| POST | `/process` | Process a new payment |
| POST | `/{id}/refund` | Refund a payment |

## API Examples

### 1. Health Check
```bash
curl http://localhost:8082/payments/health
```
**Response:**
```
Payments Service is running!
```

### 2. Process a Payment
```bash
curl -X POST http://localhost:8082/payments/process \
  -H "Content-Type: application/json" \
  -d '{
    "orderId": "ORD-004",
    "customerId": "CUST-004",
    "amount": 199.99,
    "paymentMethod": "CREDIT_CARD",
    "cardNumber": "4111111111111111",
    "cardHolderName": "John Doe",
    "expiryDate": "12/25",
    "cvv": "123"
  }'
```

**Response:**
```json
{
  "id": 4,
  "orderId": "ORD-004",
  "customerId": "CUST-004",
  "amount": 199.99,
  "status": "COMPLETED",
  "paymentMethod": "CREDIT_CARD",
  "transactionId": "uuid-generated",
  "createdAt": "2024-01-15T10:30:00",
  "processedAt": "2024-01-15T10:30:00",
  "message": "Payment processed successfully",
  "success": true
}
```

### 3. Get All Payments
```bash
curl http://localhost:8082/payments
```

**Response:**
```json
[
  {
    "id": 1,
    "orderId": "ORD-001",
    "customerId": "CUST-001",
    "amount": 99.99,
    "status": "COMPLETED",
    "paymentMethod": "CREDIT_CARD",
    "transactionId": "TXN-001",
    "createdAt": "2024-01-15T08:30:00",
    "processedAt": "2024-01-15T08:30:00",
    "message": "Payment found",
    "success": true
  },
  {
    "id": 2,
    "orderId": "ORD-002",
    "customerId": "CUST-002",
    "amount": 1500.00,
    "status": "FAILED",
    "paymentMethod": "DEBIT_CARD",
    "transactionId": "TXN-002",
    "createdAt": "2024-01-15T09:30:00",
    "processedAt": null,
    "message": "Payment found",
    "success": true
  }
]
```

### 4. Get Payment by ID
```bash
curl http://localhost:8082/payments/1
```

### 5. Get Payment by Order ID
```bash
curl http://localhost:8082/payments/order/ORD-001
```

### 6. Get Payments by Customer ID
```bash
curl http://localhost:8082/payments/customer/CUST-001
```

### 7. Refund a Payment
```bash
curl -X POST http://localhost:8082/payments/1/refund
```

**Response:**
```json
{
  "id": 1,
  "orderId": "ORD-001",
  "customerId": "CUST-001",
  "amount": 99.99,
  "status": "REFUNDED",
  "paymentMethod": "CREDIT_CARD",
  "transactionId": "TXN-001",
  "createdAt": "2024-01-15T08:30:00",
  "processedAt": "2024-01-15T10:35:00",
  "message": "Payment refunded successfully",
  "success": true
}
```

## Database

The service uses H2 in-memory database for development:

- **URL:** `jdbc:h2:mem:paymentsdb`
- **Username:** `sa`
- **Password:** `password`
- **Console:** http://localhost:8082/h2-console

## Sample Data

The service automatically initializes with sample payment data:

1. **ORD-001** - Completed payment ($99.99)
2. **ORD-002** - Failed payment ($1500.00) - Simulates failure for amounts > $1000
3. **ORD-003** - Pending payment ($299.99)

## Payment Processing Logic

- **Amount ≤ $1000:** Payment succeeds
- **Amount > $1000:** Payment fails (simulation)
- **Real-world integration:** Would connect to payment gateways like Stripe, PayPal, etc.

## Error Handling

The service provides comprehensive error handling:

- **Validation errors:** Invalid request data
- **Business logic errors:** Payment processing failures
- **System errors:** Database or service errors

## Testing the Service

### Using cURL

```bash
# Test health endpoint
curl http://localhost:8082/payments/health

# Test payment processing
curl -X POST http://localhost:8082/payments/process \
  -H "Content-Type: application/json" \
  -d '{
    "orderId": "TEST-001",
    "customerId": "TEST-CUST",
    "amount": 50.00,
    "paymentMethod": "CREDIT_CARD",
    "cardNumber": "4111111111111111",
    "cardHolderName": "Test User",
    "expiryDate": "12/25",
    "cvv": "123"
  }'
```

### Using Postman

Import the following collection:

```json
{
  "info": {
    "name": "Payments Service API",
    "description": "API tests for the Payments Service"
  },
  "item": [
    {
      "name": "Health Check",
      "request": {
        "method": "GET",
        "url": "http://localhost:8082/payments/health"
      }
    },
    {
      "name": "Process Payment",
      "request": {
        "method": "POST",
        "url": "http://localhost:8082/payments/process",
        "header": [
          {
            "key": "Content-Type",
            "value": "application/json"
          }
        ],
        "body": {
          "mode": "raw",
          "raw": "{\n  \"orderId\": \"TEST-001\",\n  \"customerId\": \"TEST-CUST\",\n  \"amount\": 50.00,\n  \"paymentMethod\": \"CREDIT_CARD\",\n  \"cardNumber\": \"4111111111111111\",\n  \"cardHolderName\": \"Test User\",\n  \"expiryDate\": \"12/25\",\n  \"cvv\": \"123\"\n}"
        }
      }
    }
  ]
}
```

## Troubleshooting

### Common Issues

1. **Port already in use:**
   - Change port in `application.properties`
   - Kill process using port 8082

2. **Database connection issues:**
   - Check H2 console at http://localhost:8082/h2-console
   - Verify database properties in `application.properties`

3. **Build errors:**
   - Ensure Java 11+ is installed
   - Run `mvn clean install` to rebuild

### Logs

Check application logs for detailed error information:
```bash
tail -f logs/application.log
```

## Next Steps

- Integrate with real payment gateways
- Add authentication and authorization
- Implement webhook notifications
- Add payment analytics and reporting
- Implement retry mechanisms for failed payments
- Add audit logging for compliance

## Support

For issues or questions, check the logs or contact the development team. 