# SOAP UI Testing for CatalogService

## 1. Test Suite Overview

### 1.1 Test Project Structure
```
GlobalBooks-CatalogService-Tests
├── TestSuite
│   ├── TestCase: GetBookByISBN
│   ├── TestCase: GetBookAvailability
│   ├── TestCase: SearchBooks
│   ├── TestCase: UpdateBookInventory
│   └── TestCase: ErrorHandling
└── MockService: CatalogServiceMock
```

### 1.2 Test Environment Configuration
- **Service URL**: http://localhost:8080/catalog-service/CatalogService
- **WSDL Location**: http://localhost:8080/catalog-service/CatalogService?wsdl
- **Test Data**: Pre-populated database with sample books
- **Mock Services**: Simulated external dependencies

## 2. Test Case: GetBookByISBN

### 2.1 Test Request
```xml
<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
                   xmlns:cat="http://globalbooks.com/catalog">
   <soapenv:Header/>
   <soapenv:Body>
      <cat:getBookByISBN>
         <isbn>978-0-7475-3269-9</isbn>
      </cat:getBookByISBN>
   </soapenv:Body>
</soapenv:Envelope>
```

### 2.2 Expected Response
```xml
<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
                   xmlns:cat="http://globalbooks.com/catalog">
   <soapenv:Header/>
   <soapenv:Body>
      <cat:getBookByISBNResponse>
         <book>
            <isbn>978-0-7475-3269-9</isbn>
            <title>Harry Potter and the Philosopher's Stone</title>
            <author>J.K. Rowling</author>
            <publisher>Bloomsbury</publisher>
            <publicationYear>1997</publicationYear>
            <price>12.99</price>
            <category>Fantasy</category>
            <description>A young wizard discovers his magical heritage</description>
            <inventoryCount>50</inventoryCount>
         </book>
      </cat:getBookByISBNResponse>
   </soapenv:Body>
</soapenv:Envelope>
```

### 2.3 Test Assertions
```groovy
// Response time assertion
assert messageExchange.getTimeTaken() < 1000

// Status assertion
assert messageExchange.getResponse().getStatus() == 200

// Content assertions
def response = messageExchange.getResponseContent()
assert response.contains("Harry Potter and the Philosopher's Stone")
assert response.contains("J.K. Rowling")
assert response.contains("978-0-7475-3269-9")

// Schema validation
assert messageExchange.getResponse().getContentAsString().matches(".*<isbn>.*</isbn>.*")
assert messageExchange.getResponse().getContentAsString().matches(".*<title>.*</title>.*")
assert messageExchange.getResponse().getContentAsString().matches(".*<author>.*</author>.*")

// Business logic assertions
def isbn = response.getNodeValue("//isbn")
def title = response.getNodeValue("//title")
def inventory = response.getNodeValue("//inventoryCount")

assert isbn == "978-0-7475-3269-9"
assert title != null && title.length() > 0
assert inventory.toInteger() >= 0
```

## 3. Test Case: GetBookAvailability

### 3.1 Test Request
```xml
<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
                   xmlns:cat="http://globalbooks.com/catalog">
   <soapenv:Header/>
   <soapenv:Body>
      <cat:getBookAvailability>
         <isbn>978-0-7475-3269-9</isbn>
      </cat:getBookAvailability>
   </soapenv:Body>
</soapenv:Envelope>
```

### 3.2 Expected Response
```xml
<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
                   xmlns:cat="http://globalbooks.com/catalog">
   <soapenv:Header/>
   <soapenv:Body>
      <cat:getBookAvailabilityResponse>
         <availability>
            <isbn>978-0-7475-3269-9</isbn>
            <available>true</available>
            <quantity>50</quantity>
            <estimatedDelivery>2024-01-15</estimatedDelivery>
         </availability>
      </cat:getBookAvailabilityResponse>
   </soapenv:Body>
</soapenv:Envelope>
```

### 3.3 Test Assertions
```groovy
// Response validation
def response = messageExchange.getResponseContent()
assert response.contains("978-0-7475-3269-9")

// Business logic assertions
def available = response.getNodeValue("//available")
def quantity = response.getNodeValue("//quantity")

assert available == "true" || available == "false"
assert quantity.toInteger() >= 0

// Availability logic
if (quantity.toInteger() > 0) {
    assert available == "true"
} else {
    assert available == "false"
}

// Date format validation
def deliveryDate = response.getNodeValue("//estimatedDelivery")
if (deliveryDate != null) {
    assert deliveryDate.matches("\\d{4}-\\d{2}-\\d{2}")
}
```

## 4. Test Case: SearchBooks

### 4.1 Test Request
```xml
<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
                   xmlns:cat="http://globalbooks.com/catalog">
   <soapenv:Header/>
   <soapenv:Body>
      <cat:searchBooks>
         <searchCriteria>
            <title>Harry Potter</title>
            <category>Fantasy</category>
            <minPrice>10.00</minPrice>
            <maxPrice>20.00</maxPrice>
            <availableOnly>true</availableOnly>
         </searchCriteria>
      </cat:searchBooks>
   </soapenv:Body>
</soapenv:Envelope>
```

### 4.2 Expected Response
```xml
<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
                   xmlns:cat="http://globalbooks.com/catalog">
   <soapenv:Header/>
   <soapenv:Body>
      <cat:searchBooksResponse>
         <books>
            <book>
               <isbn>978-0-7475-3269-9</isbn>
               <title>Harry Potter and the Philosopher's Stone</title>
               <author>J.K. Rowling</author>
               <price>12.99</price>
               <category>Fantasy</category>
               <inventoryCount>50</inventoryCount>
            </book>
            <book>
               <isbn>978-0-7475-3849-3</isbn>
               <title>Harry Potter and the Chamber of Secrets</title>
               <author>J.K. Rowling</author>
               <price>13.99</price>
               <category>Fantasy</category>
               <inventoryCount>35</inventoryCount>
            </book>
         </books>
      </cat:searchBooksResponse>
   </soapenv:Body>
</soapenv:Envelope>
```

### 4.3 Test Assertions
```groovy
// Response structure validation
def response = messageExchange.getResponseContent()
assert response.contains("<books>")
assert response.contains("</books>")

// Search criteria validation
def title = response.getNodeValue("//title")
def category = response.getNodeValue("//category")
def price = response.getNodeValue("//price")

// All returned books should match search criteria
def bookNodes = response.getNodeValues("//book")
assert bookNodes.size() > 0

bookNodes.each { book ->
    def bookTitle = book.getNodeValue("title")
    def bookCategory = book.getNodeValue("category")
    def bookPrice = book.getNodeValue("price").toBigDecimal()
    
    // Title should contain search term
    assert bookTitle.toLowerCase().contains("harry potter")
    
    // Category should match
    assert bookCategory == "Fantasy"
    
    // Price should be within range
    assert bookPrice >= 10.00 && bookPrice <= 20.00
    
    // Available books only
    def inventory = book.getNodeValue("inventoryCount").toInteger()
    assert inventory > 0
}
```

## 5. Test Case: UpdateBookInventory

### 5.1 Test Request
```xml
<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
                   xmlns:cat="http://globalbooks.com/catalog">
   <soapenv:Header/>
   <soapenv:Body>
      <cat:updateBookInventory>
         <inventoryUpdate>
            <isbn>978-0-7475-3269-9</isbn>
            <quantityChange>-5</quantityChange>
            <reason>Order fulfillment</reason>
         </inventoryUpdate>
      </cat:updateBookInventory>
   </soapenv:Body>
</soapenv:Envelope>
```

### 5.2 Expected Response
```xml
<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
                   xmlns:cat="http://globalbooks.com/catalog">
   <soapenv:Header/>
   <soapenv:Body>
      <cat:updateBookInventoryResponse>
         <result>
            <success>true</success>
            <message>Inventory updated successfully</message>
         </result>
      </cat:updateBookInventoryResponse>
   </soapenv:Body>
</soapenv:Envelope>
```

### 5.3 Test Assertions
```groovy
// Response validation
def response = messageExchange.getResponseContent()
assert response.contains("<result>")
assert response.contains("</result>")

// Success validation
def success = response.getNodeValue("//success")
def message = response.getNodeValue("//message")

assert success == "true"
assert message.contains("successfully")

// Verify inventory was actually updated
// This requires a subsequent call to getBookAvailability
def availabilityRequest = """
<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
                   xmlns:cat="http://globalbooks.com/catalog">
   <soapenv:Header/>
   <soapenv:Body>
      <cat:getBookAvailability>
         <isbn>978-0-7475-3269-9</isbn>
      </cat:getBookAvailability>
   </soapenv:Body>
</soapenv:Envelope>
"""

// Send follow-up request to verify change
def availabilityResponse = testRunner.runTestStepByName("GetBookAvailability")
def newQuantity = availabilityResponse.getResponseContent().getNodeValue("//quantity")

// Quantity should be reduced by 5
assert newQuantity.toInteger() == 45
```

## 6. Test Case: Error Handling

### 6.1 Book Not Found Test
```xml
<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
                   xmlns:cat="http://globalbooks.com/catalog">
   <soapenv:Header/>
   <soapenv:Body>
      <cat:getBookByISBN>
         <isbn>INVALID-ISBN-123</isbn>
      </cat:getBookByISBN>
   </soapenv:Body>
</soapenv:Envelope>
```

### 6.2 Expected Fault Response
```xml
<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
                   xmlns:cat="http://globalbooks.com/catalog">
   <soapenv:Header/>
   <soapenv:Body>
      <soapenv:Fault>
         <faultcode>soapenv:Server</faultcode>
         <faultstring>Book not found with ISBN: INVALID-ISBN-123</faultstring>
         <detail>
            <cat:BookNotFoundException>
               <message>Book not found with ISBN: INVALID-ISBN-123</message>
            </cat:BookNotFoundException>
         </detail>
      </soapenv:Fault>
   </soapenv:Body>
</soapenv:Envelope>
```

### 6.3 Error Handling Assertions
```groovy
// Fault response validation
def response = messageExchange.getResponseContent()
assert response.contains("<soapenv:Fault>")

// Fault code validation
def faultCode = response.getNodeValue("//faultcode")
assert faultCode == "soapenv:Server"

// Fault message validation
def faultString = response.getNodeValue("//faultstring")
assert faultString.contains("Book not found")

// Custom fault detail validation
def detail = response.getNodeValue("//detail")
assert detail.contains("BookNotFoundException")
```

## 7. Performance Testing

### 7.1 Load Test Configuration
- **Concurrent Users**: 10, 25, 50, 100
- **Test Duration**: 5 minutes per load level
- **Ramp-up Time**: 30 seconds
- **Think Time**: 2 seconds between requests

### 7.2 Performance Assertions
```groovy
// Response time assertions
def responseTime = messageExchange.getTimeTaken()
assert responseTime < 2000  // 2 seconds max

// Throughput assertions
def throughput = testRunner.getTestSuite().getPropertyValue("throughput")
assert throughput.toDouble() > 10.0  // 10 requests per second minimum

// Error rate assertions
def errorRate = testRunner.getTestSuite().getPropertyValue("errorRate")
assert errorRate.toDouble() < 0.05  // Less than 5% errors
```

## 8. Test Data Management

### 8.1 Test Data Setup
```groovy
// Setup test data before test execution
def setupTestData() {
    // Insert test books
    def testBooks = [
        [isbn: "978-0-7475-3269-9", title: "Harry Potter and the Philosopher's Stone", author: "J.K. Rowling"],
        [isbn: "978-0-7475-3849-3", title: "Harry Potter and the Chamber of Secrets", author: "J.K. Rowling"],
        [isbn: "978-0-7475-4625-2", title: "Harry Potter and the Prisoner of Azkaban", author: "J.K. Rowling"]
    ]
    
    testBooks.each { book ->
        // Insert book into test database
        // This would typically be done through a test data service
    }
}

// Cleanup test data after test execution
def cleanupTestData() {
    // Remove test books from database
    // This ensures test isolation
}
```

### 8.2 Test Environment Variables
```groovy
// Environment-specific configuration
def environment = testRunner.getTestSuite().getPropertyValue("environment")
def baseUrl = testRunner.getTestSuite().getPropertyValue("baseUrl")

if (environment == "local") {
    baseUrl = "http://localhost:8080"
} else if (environment == "staging") {
    baseUrl = "https://staging.globalbooks.com"
} else if (environment == "production") {
    baseUrl = "https://api.globalbooks.com"
}

// Update service URL
def serviceUrl = baseUrl + "/catalog-service/CatalogService"
testRunner.getTestSuite().setPropertyValue("serviceUrl", serviceUrl)
```

## 9. Test Execution and Reporting

### 9.1 Test Execution Order
1. **Setup**: Initialize test data and environment
2. **Positive Tests**: Test successful operations
3. **Negative Tests**: Test error conditions
4. **Performance Tests**: Load and stress testing
5. **Cleanup**: Remove test data and restore state

### 9.2 Test Reports
- **Test Results Summary**: Pass/fail statistics
- **Performance Metrics**: Response times and throughput
- **Error Analysis**: Detailed error information
- **Coverage Report**: Test coverage analysis
- **Recommendations**: Areas for improvement 