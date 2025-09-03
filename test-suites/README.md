# GlobalBooks Inc. - Test Suites Documentation

## Overview

This directory contains comprehensive test suites for all GlobalBooks microservices, including unit tests, integration tests, security tests, performance tests, and end-to-end tests.

## Test Suite Structure

```
test-suites/
├── postman/                           # Postman API test collections
│   └── GlobalBooks-API-Tests.postman_collection.json
├── soap-ui/                           # SOAP UI test projects
│   └── CatalogService-TestSuite.xml
├── test-config.yml                    # Centralized test configuration
├── run-tests.sh                       # Linux/Mac test execution script
├── run-tests.bat                      # Windows test execution script
└── README.md                          # This file
```

## Test Types

### 1. Unit Tests
- **Purpose**: Test individual components in isolation
- **Coverage**: Service classes, controllers, repositories, utilities
- **Framework**: JUnit 5 + Spring Boot Test
- **Execution**: Maven test phase

### 2. Integration Tests
- **Purpose**: Test service interactions and database operations
- **Coverage**: Service-to-service communication, database operations
- **Framework**: Spring Boot Test + TestContainers
- **Execution**: Maven integration-test phase

### 3. Security Tests
- **Purpose**: Validate security configurations and access controls
- **Coverage**: OAuth2 endpoints, JWT validation, role-based access
- **Framework**: Spring Security Test + custom security assertions
- **Execution**: Dedicated security test suite

### 4. Performance Tests
- **Purpose**: Validate service performance under load
- **Coverage**: Response times, throughput, resource usage
- **Framework**: Custom performance testing + monitoring
- **Execution**: Standalone performance test suite

### 5. End-to-End Tests
- **Purpose**: Test complete business workflows
- **Coverage**: Order creation → Payment → Shipping flow
- **Framework**: Custom E2E testing framework
- **Execution**: Dedicated E2E test suite

## Test Configuration

### Environment Configuration

The `test-config.yml` file contains centralized configuration for all test environments:

```yaml
test:
  environments:
    local:
      base_url: http://localhost
      catalog_port: 8080
      orders_port: 8081
      payments_port: 8082
      shipping_port: 8083
    staging:
      base_url: https://staging.globalbooks.com
      # ... staging configuration
    production:
      base_url: https://api.globalbooks.com
      # ... production configuration
```

### Test Data Configuration

Pre-configured test data for consistent testing:

```yaml
test:
  data:
    books:
      - isbn: "978-0-7475-3269-9"
        title: "Harry Potter and the Philosopher's Stone"
        author: "J.K. Rowling"
        # ... additional book properties
    orders:
      - order_id: "ORD-001-2025"
        customer_id: "CUST-001"
        # ... additional order properties
    users:
      - username: "testuser"
        password: "testpass"
        roles: ["USER"]
        # ... additional user properties
```

## Running Tests

### Prerequisites

1. **Docker**: Running for containerized services
2. **Java 11+**: For Maven-based tests
3. **Maven**: For building and running tests
4. **curl**: For HTTP testing (optional)
5. **jq**: For JSON processing (optional)

### Quick Start

#### Linux/Mac
```bash
# Navigate to test-suites directory
cd test-suites

# Run all tests (local environment)
./run-tests.sh

# Run tests for specific environment
./run-tests.sh staging

# Run tests with verbose output
./run-tests.sh local false true
```

#### Windows
```cmd
REM Navigate to test-suites directory
cd test-suites

REM Run all tests (local environment)
run-tests.bat

REM Run tests for specific environment
run-tests.bat staging

REM Run tests with verbose output
run-tests.bat local false true
```

### Manual Test Execution

#### 1. Unit Tests
```bash
# Run unit tests for specific service
cd catalog-service
mvn test

# Run all unit tests
cd ..
mvn test -pl catalog-service,orders-service,payments-service,shipping-service
```

#### 2. Integration Tests
```bash
# Start required services
docker-compose up -d rabbitmq h2-database

# Run integration tests
mvn verify -DskipUnitTests=true
```

#### 3. Security Tests
```bash
# Test OAuth2 endpoints
curl -X POST http://localhost:8081/oauth2/token \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "grant_type=client_credentials&client_id=test-client&client_secret=test-secret"

# Test protected endpoints
curl -H "Authorization: Bearer <token>" \
  http://localhost:8081/api/v1/orders
```

#### 4. Performance Tests
```bash
# Run load tests
ab -n 1000 -c 10 http://localhost:8081/actuator/health

# Monitor performance metrics
curl http://localhost:8081/actuator/metrics
```

## Test Results and Reporting

### Test Output Location

Test results are stored in timestamped directories:

```
test-results/
└── test-run_20250115_143022/
    ├── unit-tests/
    ├── integration-tests/
    ├── security-tests/
    ├── performance-tests/
    ├── e2e-tests/
    └── reports/
        ├── comprehensive-test-report.html
        ├── unit-test-summary.txt
        ├── integration-test-summary.txt
        ├── security-test-summary.txt
        ├── performance-test-summary.txt
        └── e2e-test-summary.txt
```

### Comprehensive HTML Report

The test execution generates a comprehensive HTML report with:

- Test execution summary
- Individual test suite results
- Performance metrics
- Error details and logs
- Links to detailed test logs

### Test Logs

Complete test execution logs are saved with timestamps:

```
test-results/
└── test-execution_20250115_143022.log
```

## Test Data Management

### Test Data Setup

Test data is automatically managed during test execution:

1. **Setup Phase**: Initialize test databases with sample data
2. **Execution Phase**: Use isolated test data for each test
3. **Cleanup Phase**: Remove test data and restore original state

### Data Isolation

- Each test uses isolated data sets
- Database transactions ensure data consistency
- Test data is automatically cleaned up after execution

## Security Testing

### OAuth2 Testing

Test OAuth2 implementation with various scenarios:

```bash
# Test client credentials flow
curl -X POST http://localhost:8081/oauth2/token \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "grant_type=client_credentials&client_id=test-client&client_secret=test-secret"

# Test password flow
curl -X POST http://localhost:8081/oauth2/token \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "grant_type=password&username=testuser&password=testpass&client_id=web-client&client_secret=web-secret"
```

### WS-Security Testing

Test SOAP service security:

```xml
<soapenv:Header>
   <wsse:Security xmlns:wsse="http://docs.oasis-open.org/wss/2004/01/oasis-200401-wss-wssecurity-secext-1.0.xsd">
      <wsse:UsernameToken>
         <wsse:Username>testuser</wsse:Username>
         <wsse:Password>testpass</wsse:Password>
      </wsse:UsernameToken>
   </wsse:Security>
</soapenv:Header>
```

## Performance Testing

### Load Testing

Configure load test parameters in `test-config.yml`:

```yaml
test:
  configuration:
    load_testing:
      concurrent_users: [10, 25, 50, 100]
      test_duration: 300  # 5 minutes
      ramp_up_time: 30    # 30 seconds
      think_time: 2       # 2 seconds
      max_response_time: 2000  # 2 seconds
      max_error_rate: 0.05    # 5%
```

### Performance Thresholds

Define performance expectations:

```yaml
test:
  configuration:
    performance:
      response_time:
        p50: 100    # 50% of requests under 100ms
        p90: 200    # 90% of requests under 200ms
        p95: 500    # 95% of requests under 500ms
        p99: 1000   # 99% of requests under 1s
      throughput:
        min_requests_per_second: 10
        target_requests_per_second: 50
      availability:
        min_uptime: 0.995  # 99.5%
```

## Troubleshooting

### Common Issues

#### 1. Docker Services Not Starting
```bash
# Check Docker status
docker info

# Start Docker services manually
docker-compose up -d rabbitmq h2-database
```

#### 2. Port Conflicts
```bash
# Check port usage
netstat -tulpn | grep :8080
netstat -tulpn | grep :8081
netstat -tulpn | grep :8082
netstat -tulpn | grep :8083

# Stop conflicting services
sudo lsof -ti:8080 | xargs kill -9
```

#### 3. Test Failures
```bash
# Check test logs
tail -f test-results/test-execution_*.log

# Run individual test suites
./run-tests.sh local false true
```

#### 4. Maven Issues
```bash
# Clean and rebuild
mvn clean install

# Skip tests temporarily
mvn install -DskipTests=true
```

### Debug Mode

Enable verbose logging for debugging:

```bash
# Enable verbose output
./run-tests.sh local false true

# Check individual service logs
docker logs globalbooks-rabbitmq
docker logs globalbooks-h2-database
```

## Continuous Integration

### CI/CD Integration

Test suites can be integrated into CI/CD pipelines:

```yaml
# GitHub Actions example
- name: Run Test Suites
  run: |
    cd test-suites
    chmod +x run-tests.sh
    ./run-tests.sh local false false

- name: Upload Test Results
  uses: actions/upload-artifact@v2
  with:
    name: test-results
    path: test-results/
```

### Test Automation

Automate test execution in different environments:

```bash
# Development environment
./run-tests.sh local

# Staging environment
./run-tests.sh staging

# Production environment (read-only tests)
./run-tests.sh production
```

## Best Practices

### Test Design

1. **Test Isolation**: Each test should be independent
2. **Data Management**: Use isolated test data
3. **Cleanup**: Always clean up after tests
4. **Assertions**: Use meaningful assertions
5. **Documentation**: Document test scenarios

### Test Execution

1. **Order**: Run tests in logical order
2. **Parallelization**: Use parallel execution where possible
3. **Monitoring**: Monitor test execution and results
4. **Reporting**: Generate comprehensive reports
5. **Maintenance**: Keep test suites updated

### Security Testing

1. **Authentication**: Test all authentication methods
2. **Authorization**: Validate role-based access
3. **Input Validation**: Test for security vulnerabilities
4. **Encryption**: Verify data encryption
5. **Compliance**: Ensure security compliance

## Support and Maintenance

### Updating Test Suites

1. **Regular Updates**: Update test data and configurations
2. **Version Compatibility**: Ensure compatibility with service versions
3. **New Features**: Add tests for new functionality
4. **Bug Fixes**: Update tests for bug fixes
5. **Performance**: Optimize test execution time

### Getting Help

1. **Documentation**: Check this README and related docs
2. **Logs**: Review test execution logs
3. **Issues**: Report issues with detailed information
4. **Community**: Seek help from development team
5. **Resources**: Use available testing resources

## Conclusion

This comprehensive test suite provides thorough testing coverage for all GlobalBooks microservices. Regular execution ensures service quality, security, and performance while providing detailed insights into system behavior and reliability.

For questions or issues, please refer to the troubleshooting section or contact the development team. 