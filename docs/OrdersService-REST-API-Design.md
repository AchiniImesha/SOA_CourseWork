# OrdersService REST API Design

## 1. API Overview

### 1.1 Service Information
- **Base URL**: `http://localhost:8081/orders-service`
- **API Version**: v1
- **Content Type**: application/json
- **Authentication**: OAuth2 Bearer Token
- **Rate Limiting**: 100 requests per minute per client

### 1.2 API Endpoints Summary
| Method | Endpoint | Description | Authentication |
|--------|----------|-------------|----------------|
| POST | `/orders` | Create a new order | Required |
| GET | `/orders/{id}` | Get order by ID | Required |
| GET | `/orders` | List all orders (paginated) | Required |
| PUT | `/orders/{id}/status` | Update order status | Required |
| DELETE | `/orders/{id}` | Cancel order | Required |
| GET | `/orders/{id}/items` | Get order items | Required |

## 2. Endpoint Details

### 2.1 POST /orders - Create Order

#### 2.1.1 Request Headers
```
Content-Type: application/json
Authorization: Bearer {access_token}
X-Request-ID: {unique_request_id}
```

#### 2.1.2 Request Body
```json
{
  "customerId": "CUST-001",
  "customerName": "John Doe",
  "customerEmail": "john.doe@example.com",
  "shippingAddress": {
    "street": "123 Main Street",
    "city": "New York",
    "state": "NY",
    "zipCode": "10001",
    "country": "USA"
  },
  "billingAddress": {
    "street": "123 Main Street",
    "city": "New York",
    "state": "NY",
    "zipCode": "10001",
    "country": "USA"
  },
  "items": [
    {
      "isbn": "978-0-7475-3269-9",
      "quantity": 2,
      "unitPrice": 12.99
    },
    {
      "isbn": "978-0-7475-3849-3",
      "quantity": 1,
      "unitPrice": 13.99
    }
  ],
  "paymentMethod": "CREDIT_CARD",
  "paymentDetails": {
    "cardType": "VISA",
    "lastFourDigits": "1234",
    "expiryMonth": 12,
    "expiryYear": 2025
  },
  "specialInstructions": "Please gift wrap the books"
}
```

#### 2.1.3 Response (201 Created)
```json
{
  "orderId": "ORD-2024-001",
  "status": "PENDING",
  "createdAt": "2024-01-15T10:30:00Z",
  "updatedAt": "2024-01-15T10:30:00Z",
  "customerId": "CUST-001",
  "customerName": "John Doe",
  "customerEmail": "john.doe@example.com",
  "shippingAddress": {
    "street": "123 Main Street",
    "city": "New York",
    "state": "NY",
    "zipCode": "10001",
    "country": "USA"
  },
  "billingAddress": {
    "street": "123 Main Street",
    "city": "New York",
    "state": "NY",
    "zipCode": "10001",
    "country": "USA"
  },
  "items": [
    {
      "itemId": "ITEM-001",
      "isbn": "978-0-7475-3269-9",
      "title": "Harry Potter and the Philosopher's Stone",
      "author": "J.K. Rowling",
      "quantity": 2,
      "unitPrice": 12.99,
      "totalPrice": 25.98
    },
    {
      "itemId": "ITEM-002",
      "isbn": "978-0-7475-3849-3",
      "title": "Harry Potter and the Chamber of Secrets",
      "author": "J.K. Rowling",
      "quantity": 1,
      "unitPrice": 13.99,
      "totalPrice": 13.99
    }
  ],
  "subtotal": 39.97,
  "tax": 3.20,
  "shipping": 5.99,
  "total": 49.16,
  "paymentMethod": "CREDIT_CARD",
  "paymentStatus": "PENDING",
  "estimatedDelivery": "2024-01-20T14:00:00Z",
  "specialInstructions": "Please gift wrap the books"
}
```

### 2.2 GET /orders/{id} - Get Order by ID

#### 2.2.1 Request Headers
```
Authorization: Bearer {access_token}
Accept: application/json
```

#### 2.2.2 Path Parameters
- `id`: Order ID (e.g., "ORD-2024-001")

#### 2.2.3 Response (200 OK)
```json
{
  "orderId": "ORD-2024-001",
  "status": "CONFIRMED",
  "createdAt": "2024-01-15T10:30:00Z",
  "updatedAt": "2024-01-15T11:15:00Z",
  "customerId": "CUST-001",
  "customerName": "John Doe",
  "customerEmail": "john.doe@example.com",
  "shippingAddress": {
    "street": "123 Main Street",
    "city": "New York",
    "state": "NY",
    "zipCode": "10001",
    "country": "USA"
  },
  "billingAddress": {
    "street": "123 Main Street",
    "city": "New York",
    "state": "NY",
    "zipCode": "10001",
    "country": "USA"
  },
  "items": [
    {
      "itemId": "ITEM-001",
      "isbn": "978-0-7475-3269-9",
      "title": "Harry Potter and the Philosopher's Stone",
      "author": "J.K. Rowling",
      "quantity": 2,
      "unitPrice": 12.99,
      "totalPrice": 25.98
    },
    {
      "itemId": "ITEM-002",
      "isbn": "978-0-7475-3849-3",
      "title": "Harry Potter and the Chamber of Secrets",
      "author": "J.K. Rowling",
      "quantity": 1,
      "unitPrice": 13.99,
      "totalPrice": 13.99
    }
  ],
  "subtotal": 39.97,
  "tax": 3.20,
  "shipping": 5.99,
  "total": 49.16,
  "paymentMethod": "CREDIT_CARD",
  "paymentStatus": "COMPLETED",
  "estimatedDelivery": "2024-01-20T14:00:00Z",
  "specialInstructions": "Please gift wrap the books",
  "orderHistory": [
    {
      "timestamp": "2024-01-15T10:30:00Z",
      "status": "PENDING",
      "description": "Order created"
    },
    {
      "timestamp": "2024-01-15T11:00:00Z",
      "status": "PAYMENT_PROCESSING",
      "description": "Payment processing started"
    },
    {
      "timestamp": "2024-01-15T11:15:00Z",
      "status": "CONFIRMED",
      "description": "Payment confirmed, order confirmed"
    }
  ]
}
```

### 2.3 GET /orders - List Orders (Paginated)

#### 2.3.1 Query Parameters
- `page`: Page number (default: 0)
- `size`: Page size (default: 20, max: 100)
- `status`: Filter by order status
- `customerId`: Filter by customer ID
- `startDate`: Filter orders from date (ISO 8601)
- `endDate`: Filter orders to date (ISO 8601)
- `sortBy`: Sort field (default: "createdAt")
- `sortOrder`: Sort direction (asc/desc, default: "desc")

#### 2.3.2 Response (200 OK)
```json
{
  "content": [
    {
      "orderId": "ORD-2024-001",
      "status": "CONFIRMED",
      "createdAt": "2024-01-15T10:30:00Z",
      "customerName": "John Doe",
      "total": 49.16,
      "itemCount": 3
    },
    {
      "orderId": "ORD-2024-002",
      "status": "PENDING",
      "createdAt": "2024-01-15T09:15:00Z",
      "customerName": "Jane Smith",
      "total": 67.50,
      "itemCount": 2
    }
  ],
  "pageable": {
    "sort": {
      "sorted": true,
      "unsorted": false,
      "empty": false
    },
    "pageNumber": 0,
    "pageSize": 20,
    "offset": 0,
    "paged": true,
    "unpaged": false
  },
  "totalElements": 2,
  "totalPages": 1,
  "last": true,
  "first": true,
  "sort": {
    "sorted": true,
    "unsorted": false,
    "empty": false
  },
  "numberOfElements": 2,
  "size": 20,
  "number": 0
}
```

## 3. JSON Schema for Order Creation

### 3.1 Complete JSON Schema
```json
{
  "$schema": "http://json-schema.org/draft-07/schema#",
  "title": "Order Creation Request",
  "type": "object",
  "required": ["customerId", "customerName", "customerEmail", "shippingAddress", "items"],
  "properties": {
    "customerId": {
      "type": "string",
      "pattern": "^CUST-[A-Z0-9]{3,}$",
      "description": "Unique customer identifier"
    },
    "customerName": {
      "type": "string",
      "minLength": 1,
      "maxLength": 100,
      "description": "Full name of the customer"
    },
    "customerEmail": {
      "type": "string",
      "format": "email",
      "description": "Customer's email address"
    },
    "shippingAddress": {
      "$ref": "#/definitions/Address"
    },
    "billingAddress": {
      "$ref": "#/definitions/Address",
      "description": "Billing address (defaults to shipping address if not provided)"
    },
    "items": {
      "type": "array",
      "minItems": 1,
      "maxItems": 50,
      "items": {
        "$ref": "#/definitions/OrderItem"
      },
      "description": "List of items to order"
    },
    "paymentMethod": {
      "type": "string",
      "enum": ["CREDIT_CARD", "DEBIT_CARD", "PAYPAL", "BANK_TRANSFER"],
      "default": "CREDIT_CARD",
      "description": "Preferred payment method"
    },
    "paymentDetails": {
      "$ref": "#/definitions/PaymentDetails"
    },
    "specialInstructions": {
      "type": "string",
      "maxLength": 500,
      "description": "Special instructions for the order"
    }
  },
  "definitions": {
    "Address": {
      "type": "object",
      "required": ["street", "city", "state", "zipCode", "country"],
      "properties": {
        "street": {
          "type": "string",
          "minLength": 1,
          "maxLength": 200,
          "description": "Street address"
        },
        "city": {
          "type": "string",
          "minLength": 1,
          "maxLength": 100,
          "description": "City name"
        },
        "state": {
          "type": "string",
          "minLength": 2,
          "maxLength": 50,
          "description": "State or province"
        },
        "zipCode": {
          "type": "string",
          "pattern": "^[A-Z0-9\\-\\s]{3,10}$",
          "description": "ZIP or postal code"
        },
        "country": {
          "type": "string",
          "minLength": 2,
          "maxLength": 50,
          "description": "Country name"
        }
      }
    },
    "OrderItem": {
      "type": "object",
      "required": ["isbn", "quantity"],
      "properties": {
        "isbn": {
          "type": "string",
          "pattern": "^[0-9\\-]{10,17}$",
          "description": "International Standard Book Number"
        },
        "quantity": {
          "type": "integer",
          "minimum": 1,
          "maximum": 100,
          "description": "Quantity of books to order"
        },
        "unitPrice": {
          "type": "number",
          "minimum": 0.01,
          "maximum": 999.99,
          "description": "Price per unit (optional, will be fetched from catalog if not provided)"
        }
      }
    },
    "PaymentDetails": {
      "type": "object",
      "properties": {
        "cardType": {
          "type": "string",
          "enum": ["VISA", "MASTERCARD", "AMEX", "DISCOVER"],
          "description": "Type of credit card"
        },
        "lastFourDigits": {
          "type": "string",
          "pattern": "^[0-9]{4}$",
          "description": "Last four digits of the card"
        },
        "expiryMonth": {
          "type": "integer",
          "minimum": 1,
          "maximum": 12,
          "description": "Card expiry month"
        },
        "expiryYear": {
          "type": "integer",
          "minimum": 2024,
          "maximum": 2030,
          "description": "Card expiry year"
        }
      }
    }
  }
}
```

### 3.2 Validation Rules

#### 3.2.1 Customer Information
- Customer ID must follow pattern: `CUST-` followed by 3+ alphanumeric characters
- Customer name must be 1-100 characters
- Customer email must be valid email format

#### 3.2.2 Address Validation
- All address fields are required
- Street address: 1-200 characters
- City: 1-100 characters
- State: 2-50 characters
- ZIP code: 3-10 characters (alphanumeric, hyphens, spaces)
- Country: 2-50 characters

#### 3.2.3 Order Items
- Minimum 1 item, maximum 50 items
- ISBN must be valid format (10-17 characters, numbers and hyphens)
- Quantity must be 1-100
- Unit price optional (0.01-999.99 if provided)

#### 3.2.4 Payment Information
- Payment method must be one of the allowed values
- Card details required if credit/debit card selected
- Card expiry must be valid future date

## 4. Error Handling

### 4.1 Error Response Format
```json
{
  "timestamp": "2024-01-15T10:30:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/orders",
  "details": [
    {
      "field": "customerEmail",
      "message": "must be a well-formed email address"
    },
    {
      "field": "items[0].quantity",
      "message": "must be greater than 0"
    }
  ]
}
```

### 4.2 HTTP Status Codes
- **200 OK**: Request successful
- **201 Created**: Order created successfully
- **400 Bad Request**: Validation error or invalid input
- **401 Unauthorized**: Authentication required
- **403 Forbidden**: Insufficient permissions
- **404 Not Found**: Order not found
- **409 Conflict**: Order already exists or cannot be modified
- **422 Unprocessable Entity**: Business rule violation
- **500 Internal Server Error**: Server error

## 5. API Documentation

### 5.1 OpenAPI/Swagger Specification
The complete API specification is available at:
- **Swagger UI**: `/swagger-ui.html`
- **OpenAPI JSON**: `/v3/api-docs`
- **OpenAPI YAML**: `/v3/api-docs.yaml`

### 5.2 Postman Collection
A Postman collection is available for testing:
- **Collection File**: `GlobalBooks-Orders-Service.postman_collection.json`
- **Environment Variables**: Configure base URL and authentication tokens
- **Pre-request Scripts**: Automatic token refresh
- **Test Scripts**: Response validation and assertions 