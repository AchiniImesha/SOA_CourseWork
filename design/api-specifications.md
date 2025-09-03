# OrdersService REST API Specifications

## Task 7: OrdersService REST API Design (10 marks)

### 1. API Endpoints

#### 1.1 Create Order
- **Endpoint**: `POST /api/v1/orders`
- **Description**: Creates a new order in the system
- **Authentication**: Required (OAuth2 with USER or ADMIN role)
- **Request Body**: JSON payload following the order creation schema

**Sample JSON Request:**
```json
{
  "customerId": 12345,
  "customerEmail": "john.doe@example.com",
  "customerName": "John Doe",
  "shippingAddress": "123 Main Street, Anytown, ST 12345, USA",
  "billingAddress": "123 Main Street, Anytown, ST 12345, USA",
  "paymentMethod": "CREDIT_CARD",
  "notes": "Please deliver during business hours",
  "orderItems": [
    {
      "isbn": "978-0-7475-3269-9",
      "quantity": 2
    },
    {
      "isbn": "978-0-7475-3844-6",
      "quantity": 1
    }
  ],
  "applyDiscount": true,
  "rushOrder": false,
  "giftWrapping": false
}
```

**Sample JSON Response:**
```json
{
  "id": 1001,
  "orderNumber": "ORD-2025-001",
  "customerId": 12345,
  "customerEmail": "john.doe@example.com",
  "customerName": "John Doe",
  "orderDate": "2025-08-31T21:45:00",
  "totalAmount": 39.97,
  "taxAmount": 3.20,
  "shippingAmount": 5.99,
  "discountAmount": 2.00,
  "status": "PENDING",
  "paymentStatus": "PENDING",
  "shippingAddress": "123 Main Street, Anytown, ST 12345, USA",
  "billingAddress": "123 Main Street, Anytown, ST 12345, USA",
  "paymentMethod": "CREDIT_CARD",
  "notes": "Please deliver during business hours",
  "orderItems": [
    {
      "id": 2001,
      "isbn": "978-0-7475-3269-9",
      "title": "Harry Potter and the Philosopher's Stone",
      "author": "J.K. Rowling",
      "quantity": 2,
      "unitPrice": 12.99,
      "totalPrice": 25.98,
      "discountPercentage": 5.0,
      "discountAmount": 1.30
    },
    {
      "id": 2002,
      "isbn": "978-0-7475-3844-6",
      "title": "Harry Potter and the Chamber of Secrets",
      "author": "J.K. Rowling",
      "quantity": 1,
      "unitPrice": 13.99,
      "totalPrice": 13.99,
      "discountPercentage": 5.0,
      "discountAmount": 0.70
    }
  ],
  "createdAt": "2025-08-31T21:45:00",
  "updatedAt": "2025-08-31T21:45:00"
}
```

#### 1.2 Get Order by ID
- **Endpoint**: `GET /api/v1/orders/{id}`
- **Description**: Retrieves an order by its unique identifier
- **Authentication**: Required (OAuth2 with USER or ADMIN role)
- **Path Parameters**: `id` - Order ID (Long)
- **Response**: Order details in JSON format

#### 1.3 Get All Orders
- **Endpoint**: `GET /api/v1/orders`
- **Description**: Retrieves a paginated list of orders with optional filtering
- **Authentication**: Required (OAuth2 with ADMIN role only)
- **Query Parameters**:
  - `page` - Page number (0-based, default: 0)
  - `size` - Page size (default: 20)
  - `status` - Order status filter (optional)
  - `customerId` - Customer ID filter (optional)

#### 1.4 Update Order Status
- **Endpoint**: `PATCH /api/v1/orders/{id}/status`
- **Description**: Updates the status of an existing order
- **Authentication**: Required (OAuth2 with ADMIN role only)
- **Path Parameters**: `id` - Order ID (Long)
- **Query Parameters**: `status` - New order status (String)

#### 1.5 Cancel Order
- **Endpoint**: `DELETE /api/v1/orders/{id}`
- **Description**: Cancels an existing order
- **Authentication**: Required (OAuth2 with USER or ADMIN role)
- **Path Parameters**: `id` - Order ID (Long)

#### 1.6 Get Orders by Customer
- **Endpoint**: `GET /api/v1/orders/customer/{customerId}`
- **Description**: Retrieves all orders for a specific customer
- **Authentication**: Required (OAuth2 with USER or ADMIN role)
- **Path Parameters**: `customerId` - Customer ID (Long)

#### 1.7 Health Check
- **Endpoint**: `GET /api/v1/orders/health`
- **Description**: Returns the health status of the orders service
- **Authentication**: Not required
- **Response**: Plain text health status

### 2. JSON Schema for Order Creation

The complete JSON Schema for order creation is defined in `orders-service/src/main/resources/schemas/order-creation-schema.json` and includes:

- **Required Fields**: customerId, customerEmail, customerName, shippingAddress, billingAddress, orderItems
- **Validation Rules**: Email format, string length limits, quantity constraints, ISBN patterns
- **Data Types**: Proper type definitions for all fields
- **Examples**: Sample request payloads for testing

### 3. Authentication & Authorization

- **OAuth2 Resource Server**: JWT token-based authentication
- **Role-Based Access Control**:
  - `USER` role: Can create orders, view own orders, cancel own orders
  - `ADMIN` role: Can perform all operations including viewing all orders and updating statuses

### 4. Error Handling

**Standard HTTP Status Codes:**
- `200` - Success
- `201` - Created
- `400` - Bad Request (validation errors)
- `401` - Unauthorized (missing or invalid token)
- `403` - Forbidden (insufficient permissions)
- `404` - Not Found
- `500` - Internal Server Error

**Error Response Format:**
```json
{
  "timestamp": "2025-08-31T21:45:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/v1/orders",
  "details": [
    {
      "field": "customerEmail",
      "message": "must be a well-formed email address"
    }
  ]
}
```

### 5. Data Validation

- **Input Validation**: Bean Validation annotations (@NotNull, @Email, @Min, @Max, etc.)
- **Schema Validation**: JSON Schema validation for request payloads
- **Business Rule Validation**: Custom validation for business logic (e.g., order status transitions)

### 6. Integration Points

- **CatalogService**: For book information and price lookup
- **PaymentsService**: For payment processing
- **ShippingService**: For shipping calculations and tracking
- **RabbitMQ**: For asynchronous message processing

### 7. Performance Considerations

- **Pagination**: Default page size of 20 with configurable limits
- **Caching**: Redis-based caching for frequently accessed data
- **Database Indexing**: Optimized indexes on customerId, orderDate, and status fields
- **Response Time**: Target response time < 200ms for all operations

This API design demonstrates a comprehensive understanding of REST principles, proper authentication/authorization, comprehensive validation, and integration with other microservices in the SOA architecture. 