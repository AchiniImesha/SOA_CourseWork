# BPEL Engine Deployment and Testing - Apache ODE

## 1. Apache ODE Overview

### 1.1 What is Apache ODE?
Apache ODE (Orchestration Director Engine) is an open-source BPEL engine that provides:
- **BPEL 2.0 Support**: Full compliance with WS-BPEL 2.0 specification
- **Web Services Integration**: Native support for SOAP and REST services
- **Database Persistence**: Process state persistence using various databases
- **Management Console**: Web-based administration interface
- **Scalability**: Support for clustering and load balancing

### 1.2 Architecture Components
- **ODE Engine**: Core BPEL execution engine
- **Process Store**: Repository for BPEL process definitions
- **Process Database**: Persistent storage for process instances
- **Web Console**: Administrative interface
- **Integration Layer**: Service binding and invocation

## 2. Deployment Environment Setup

### 2.1 Prerequisites
```bash
# Java Environment
Java 8 or higher
JAVA_HOME environment variable set

# Database (H2 for development, MySQL/PostgreSQL for production)
H2 Database (embedded)
MySQL 5.7+ or PostgreSQL 9.6+

# Application Server
Apache Tomcat 8.5+ or 9.0+
Apache Tomcat 10.0+ (for newer versions)

# Network Access
Port 8080 (Tomcat)
Port 8081 (ODE Web Console)
```

### 2.2 Download and Installation
```bash
# Download Apache ODE
wget https://archive.apache.org/dist/ode/apache-ode-war-1.3.9.war

# Deploy to Tomcat
cp apache-ode-war-1.3.9.war $TOMCAT_HOME/webapps/ode.war

# Start Tomcat
$TOMCAT_HOME/bin/startup.sh

# Verify deployment
curl http://localhost:8080/ode
```

## 3. BPEL Process Deployment

### 3.1 Process Package Structure
```
PlaceOrder-1.0.zip
├── PlaceOrder.bpel
├── PlaceOrder.wsdl
├── deploy.xml
├── catalog-service.wsdl
├── orders-service.wsdl
├── payments-service.wsdl
└── shipping-service.wsdl
```

### 3.2 Deployment Descriptor (deploy.xml)
```xml
<?xml version="1.0" encoding="UTF-8"?>
<deploy xmlns="http://www.apache.org/ode/schemas/dd/2007/03"
         xmlns:ode="http://www.apache.org/ode/schemas/dd/2007/03"
         xmlns:cat="http://globalbooks.com/catalog"
         xmlns:ord="http://globalbooks.com/orders"
         xmlns:pay="http://globalbooks.com/payments"
         xmlns:ship="http://globalbooks.com/shipping">

    <!-- Process Definition -->
    <process name="PlaceOrder">
        <active>true</active>
        <retired>false</retired>
        <events>
            <invoke name="PlaceOrderEvent" portType="ord:PlaceOrderPortType"/>
        </events>
        
        <!-- Process WSDL -->
        <provide partnerLink="client" service="ord:PlaceOrderService" port="PlaceOrderPort">
            <deploy:endpointReference>
                <ode:port>PlaceOrderPort</ode:port>
            </deploy:endpointReference>
        </provide>
        
        <!-- External Service Bindings -->
        <invoke partnerLink="catalogService" service="cat:CatalogService" port="CatalogServicePort">
            <deploy:endpointReference>
                <ode:port>CatalogServicePort</ode:port>
            </deploy:endpointReference>
        </invoke>
        
        <invoke partnerLink="ordersService" service="ord:OrdersService" port="OrdersServicePort">
            <deploy:endpointReference>
                <ode:port>OrdersServicePort</ode:port>
            </deploy:endpointReference>
        </invoke>
        
        <invoke partnerLink="paymentsService" service="pay:PaymentsService" port="PaymentsServicePort">
            <deploy:endpointReference>
                <ode:port>PaymentsServicePort</ode:port>
            </deploy:endpointReference>
        </invoke>
        
        <invoke partnerLink="shippingService" service="ship:ShippingService" port="ShippingServicePort">
            <deploy:endpointReference>
                <ode:port>ShippingServicePort</ode:port>
            </deploy:endpointReference>
        </invoke>
    </process>
</deploy>
```

### 3.3 Deployment Methods

#### 3.3.1 Web Console Deployment
1. **Access ODE Console**: http://localhost:8080/ode
2. **Navigate to Processes**: Click "Processes" tab
3. **Upload Package**: Click "Deploy" and select PlaceOrder-1.0.zip
4. **Verify Deployment**: Check process appears in list
5. **Activate Process**: Click "Activate" button

#### 3.3.2 Command Line Deployment
```bash
# Using ODE command line tools
$ODE_HOME/bin/ode-deploy.sh PlaceOrder-1.0.zip

# Using curl for REST API
curl -X POST \
  -H "Content-Type: application/zip" \
  --data-binary @PlaceOrder-1.0.zip \
  http://localhost:8080/ode/api/processes
```

#### 3.3.3 Ant Build Script
```xml
<!-- build.xml -->
<target name="deploy-bpel">
    <deploy-bpel 
        ode-url="http://localhost:8080/ode"
        process-package="PlaceOrder-1.0.zip"
        username="admin"
        password="admin"/>
</target>
```

## 4. Service Endpoint Configuration

### 4.1 Service Binding Configuration
```xml
<!-- Service endpoints in deploy.xml -->
<invoke partnerLink="catalogService">
    <deploy:endpointReference>
        <ode:port>CatalogServicePort</ode:port>
        <ode:address>http://localhost:8080/catalog-service/CatalogService</ode:address>
    </deploy:endpointReference>
</invoke>

<invoke partnerLink="ordersService">
    <deploy:endpointReference>
        <ode:port>OrdersServicePort</ode:port>
        <ode:address>http://localhost:8081/orders-service/orders</ode:address>
    </deploy:endpointReference>
</invoke>

<invoke partnerLink="paymentsService">
    <deploy:endpointReference>
        <ode:port>PaymentsServicePort</ode:port>
        <ode:address>http://localhost:8082/payments-service/payments</ode:address>
    </deploy:endpointReference>
</invoke>

<invoke partnerLink="shippingService">
    <deploy:endpointReference>
        <ode:port>ShippingServicePort</ode:port>
        <ode:address>http://localhost:8083/shipping-service/shipments</ode:address>
    </deploy:endpointReference>
</invoke>
```

### 4.2 Environment-Specific Configuration
```bash
# Development environment
export CATALOG_SERVICE_URL=http://localhost:8080/catalog-service/CatalogService
export ORDERS_SERVICE_URL=http://localhost:8081/orders-service/orders
export PAYMENTS_SERVICE_URL=http://localhost:8082/payments-service/payments
export SHIPPING_SERVICE_URL=http://localhost:8083/shipping-service/shipments

# Production environment
export CATALOG_SERVICE_URL=https://api.globalbooks.com/catalog-service/CatalogService
export ORDERS_SERVICE_URL=https://api.globalbooks.com/orders-service/orders
export PAYMENTS_SERVICE_URL=https://api.globalbooks.com/payments-service/payments
export SHIPPING_SERVICE_URL=https://api.globalbooks.com/shipping-service/shipments
```

## 5. Testing the Deployed Process

### 5.1 Test Client Setup
```java
// Java Test Client
package com.globalbooks.bpel.test;

import javax.xml.namespace.QName;
import javax.xml.ws.Service;
import java.net.URL;

public class PlaceOrderTestClient {
    
    public static void main(String[] args) throws Exception {
        // Service URL
        URL wsdlURL = new URL("http://localhost:8080/ode/processes/PlaceOrder?wsdl");
        QName qname = new QName("http://globalbooks.com/orders", "PlaceOrderService");
        
        // Create service
        Service service = Service.create(wsdlURL, qname);
        PlaceOrderPortType port = service.getPort(PlaceOrderPortType.class);
        
        // Prepare test order
        PlaceOrderRequest request = new PlaceOrderRequest();
        Order order = new Order();
        order.setCustomerId("CUST-001");
        order.setCustomerName("John Doe");
        order.setCustomerEmail("john.doe@example.com");
        
        // Add order items
        OrderItem item = new OrderItem();
        item.setIsbn("978-0-7475-3269-9");
        item.setQuantity(2);
        order.getItems().add(item);
        
        request.setOrder(order);
        
        // Invoke process
        PlaceOrderResponse response = port.placeOrder(request);
        
        System.out.println("Order ID: " + response.getOrderId());
        System.out.println("Status: " + response.getStatus());
        System.out.println("Total: " + response.getTotal());
    }
}
```

### 5.2 SOAP UI Test Suite
```xml
<!-- PlaceOrder-TestSuite.xml -->
<con:testSuite name="PlaceOrder Test Suite" id="test-suite-1">
    <con:settings/>
    <con:runType>SEQUENTIAL</con:runType>
    
    <con:testCase name="Test Valid Order" id="test-case-1">
        <con:settings/>
        <con:testStep name="Place Valid Order" type="request">
            <con:settings/>
            <con:config xsi:type="con:RequestStepConfig">
                <con:interface>PlaceOrderPortType</con:interface>
                <con:operation>placeOrder</con:operation>
                <con:request name="Place Valid Order" id="request-1">
                    <con:settings>
                        <con:setting id="com.eviware.soapui.impl.wsdl.WsdlRequest@request-headers">&lt;xml-fragment/></con:setting>
                    </con:settings>
                    <con:encoding>UTF-8</con:encoding>
                    <con:endpoint>http://localhost:8080/ode/processes/PlaceOrder</con:endpoint>
                    <con:request>
                        <soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
                                         xmlns:ord="http://globalbooks.com/orders">
                            <soapenv:Header/>
                            <soapenv:Body>
                                <ord:placeOrder>
                                    <order>
                                        <customerId>CUST-001</customerId>
                                        <customerName>John Doe</customerName>
                                        <customerEmail>john.doe@example.com</customerEmail>
                                        <items>
                                            <item>
                                                <isbn>978-0-7475-3269-9</isbn>
                                                <quantity>2</quantity>
                                            </item>
                                        </items>
                                    </order>
                                </ord:placeOrder>
                            </soapenv:Body>
                        </soapenv:Envelope>
                    </con:request>
                    <con:assertion type="SOAP Response" id="assertion-1"/>
                    <con:assertion type="Schema Compliance" id="assertion-2"/>
                    <con:assertion type="Response SLA" id="assertion-3">
                        <con:configuration>
                            <timeout>30000</timeout>
                        </con:configuration>
                    </con:assertion>
                </con:request>
            </con:config>
        </con:testStep>
    </con:testCase>
    
    <con:testCase name="Test Invalid Order" id="test-case-2">
        <con:settings/>
        <con:testStep name="Place Invalid Order" type="request">
            <con:settings/>
            <con:config xsi:type="con:RequestStepConfig">
                <con:interface>PlaceOrderPortType</con:interface>
                <con:operation>placeOrder</con:operation>
                <con:request name="Place Invalid Order" id="request-2">
                    <con:settings>
                        <con:setting id="com.eviware.soapui.impl.wsdl.WsdlRequest@request-headers">&lt;xml-fragment/></con:setting>
                    </con:settings>
                    <con:encoding>UTF-8</con:encoding>
                    <con:endpoint>http://localhost:8080/ode/processes/PlaceOrder</con:endpoint>
                    <con:request>
                        <soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
                                         xmlns:ord="http://globalbooks.com/orders">
                            <soapenv:Header/>
                            <soapenv:Body>
                                <ord:placeOrder>
                                    <order>
                                        <customerId></customerId>
                                        <customerName></customerName>
                                        <customerEmail>invalid-email</customerEmail>
                                        <items>
                                            <item>
                                                <isbn>INVALID-ISBN</isbn>
                                                <quantity>0</quantity>
                                            </item>
                                        </items>
                                    </order>
                                </ord:placeOrder>
                            </soapenv:Body>
                        </soapenv:Envelope>
                    </con:request>
                    <con:assertion type="SOAP Fault" id="assertion-4"/>
                </con:request>
            </con:config>
        </con:testStep>
    </con:testCase>
</con:testSuite>
```

## 6. Process Monitoring and Management

### 6.1 ODE Web Console Features
- **Process Instances**: View running and completed process instances
- **Process Variables**: Inspect variable values during execution
- **Message Flow**: Trace message exchanges between services
- **Performance Metrics**: Monitor response times and throughput
- **Error Logs**: View detailed error information

### 6.2 Process Instance Management
```bash
# List all process instances
curl http://localhost:8080/ode/api/instances

# Get specific instance details
curl http://localhost:8080/ode/api/instances/{instance-id}

# Suspend process instance
curl -X POST http://localhost:8080/ode/api/instances/{instance-id}/suspend

# Resume process instance
curl -X POST http://localhost:8080/ode/api/instances/{instance-id}/resume

# Terminate process instance
curl -X POST http://localhost:8080/ode/api/instances/{instance-id}/terminate
```

### 6.3 Logging and Debugging
```xml
<!-- log4j.properties for ODE -->
log4j.rootLogger=INFO, console, file

log4j.appender.console=org.apache.log4j.ConsoleAppender
log4j.appender.console.layout=org.apache.log4j.PatternLayout
log4j.appender.console.layout.ConversionPattern=%d{yyyy-MM-dd HH:mm:ss} %-5p %c{1}:%L - %m%n

log4j.appender.file=org.apache.log4j.RollingFileAppender
log4j.appender.file.File=${catalina.home}/logs/ode.log
log4j.appender.file.MaxFileSize=10MB
log4j.appender.file.MaxBackupIndex=10
log4j.appender.file.layout=org.apache.log4j.PatternLayout
log4j.appender.file.layout.ConversionPattern=%d{yyyy-MM-dd HH:mm:ss} %-5p %c{1}:%L - %m%n

# BPEL Process logging
log4j.logger.org.apache.ode.bpel=DEBUG
log4j.logger.org.apache.ode.bpel.runtime=DEBUG
log4j.logger.org.apache.ode.bpel.engine=DEBUG

# Service invocation logging
log4j.logger.org.apache.ode.bpel.engine.bpel=DEBUG
log4j.logger.org.apache.ode.bpel.engine.bpel.activities=DEBUG
```

## 7. Performance Testing

### 7.1 Load Testing with Apache JMeter
```xml
<!-- JMeter Test Plan -->
<TestPlan guiclass="TestPlanGui" testclass="TestPlan" testname="PlaceOrder Load Test">
    <elementProp name="TestPlan.arguments" elementType="Arguments">
        <collectionProp name="Arguments.arguments"/>
    </elementProp>
    <boolProp name="TestPlan.functional_mode">false</boolProp>
    <stringProp name="TestPlan.comments"></stringProp>
    <boolProp name="TestPlan.tearDown_on_shutdown">true</boolProp>
    <boolProp name="TestPlan.serialize_threadgroups">false</boolProp>
    
    <ThreadGroup guiclass="ThreadGroupGui" testclass="ThreadGroup" testname="PlaceOrder Thread Group">
        <elementProp name="ThreadGroup.main_controller" elementType="LoopController">
            <boolProp name="LoopController.continue_forever">false</boolProp>
            <stringProp name="LoopController.loops">100</stringProp>
        </elementProp>
        <stringProp name="ThreadGroup.on_sample_error">continue</stringProp>
        <elementProp name="ThreadGroup.scheduler" elementType="ThreadGroupScheduler">
            <boolProp name="ThreadGroupScheduler.scheduler">false</boolProp>
            <stringProp name="ThreadGroupScheduler.duration"></stringProp>
            <stringProp name="ThreadGroupScheduler.delay"></stringProp>
        </elementProp>
        <stringProp name="ThreadGroup.duration"></stringProp>
        <stringProp name="ThreadGroup.delay"></stringProp>
        <boolProp name="ThreadGroup.same_user_on_next_iteration">true</boolProp>
        <stringProp name="ThreadGroup.num_threads">10</stringProp>
        <stringProp name="ThreadGroup.ramp_time">30</stringProp>
        
        <HTTPSamplerProxy guiclass="HttpTestSampleGui" testclass="HTTPSamplerProxy" testname="PlaceOrder Request">
            <elementProp name="HTTPsampler.Arguments" elementType="Arguments">
                <collectionProp name="Arguments.arguments">
                    <elementProp name="" elementType="HTTPArgument">
                        <boolProp name="HTTPArgument.always_encode">false</boolProp>
                        <stringProp name="Argument.value"></stringProp>
                        <stringProp name="Argument.metadata">=</stringProp>
                        <boolProp name="HTTPArgument.use_equals">true</boolProp>
                        <stringProp name="Argument.name"></stringProp>
                    </elementProp>
                </collectionProp>
            </elementProp>
            <stringProp name="HTTPSampler.domain">localhost</stringProp>
            <stringProp name="HTTPSampler.port">8080</stringProp>
            <stringProp name="HTTPSampler.protocol">http</stringProp>
            <stringProp name="HTTPSampler.path">/ode/processes/PlaceOrder</stringProp>
            <stringProp name="HTTPSampler.method">POST</stringProp>
            <boolProp name="HTTPSampler.follow_redirects">true</boolProp>
            <boolProp name="HTTPSampler.auto_redirects">false</boolProp>
            <boolProp name="HTTPSampler.use_keepalive">true</boolProp>
            <boolProp name="HTTPSampler.DO_MULTIPART_POST">false</boolProp>
            <stringProp name="HTTPSampler.embedded_url_re"></stringProp>
            <stringProp name="HTTPSampler.connect_timeout"></stringProp>
            <stringProp name="HTTPSampler.response_timeout"></stringProp>
        </HTTPSamplerProxy>
    </ThreadGroup>
</TestPlan>
```

### 7.2 Performance Metrics
- **Response Time**: Average, 90th percentile, 95th percentile
- **Throughput**: Requests per second
- **Error Rate**: Percentage of failed requests
- **Resource Utilization**: CPU, memory, database connections
- **Process Instance Count**: Active and completed instances

## 8. Troubleshooting Common Issues

### 8.1 Deployment Issues
```bash
# Check Tomcat logs
tail -f $TOMCAT_HOME/logs/catalina.out

# Check ODE logs
tail -f $TOMCAT_HOME/logs/ode.log

# Verify process deployment
curl http://localhost:8080/ode/api/processes

# Check WSDL availability
curl http://localhost:8080/ode/processes/PlaceOrder?wsdl
```

### 8.2 Runtime Issues
```bash
# Check process instance status
curl http://localhost:8080/ode/api/instances

# View process variables
curl http://localhost:8080/ode/api/instances/{instance-id}/variables

# Check service endpoints
curl http://localhost:8080/ode/api/processes/PlaceOrder/endpoints
```

### 8.3 Performance Issues
- **Database Connection Pool**: Monitor connection usage
- **Memory Usage**: Check JVM heap size and garbage collection
- **Network Latency**: Verify service endpoint response times
- **Process Complexity**: Optimize BPEL process logic 