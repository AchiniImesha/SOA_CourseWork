# PlaceOrder BPEL Process Design

## 1. Process Overview

### 1.1 Business Process Description
The "PlaceOrder" BPEL process orchestrates the complete order placement workflow, integrating multiple services to process book orders from start to finish. This process demonstrates service composition and orchestration patterns in a SOA environment.

### 1.2 Process Flow
1. **Receive Order Request**: Accept order from client
2. **Validate Order**: Check order data completeness
3. **Price Lookup Loop**: Query CatalogService for each book's current price
4. **Calculate Totals**: Compute order totals with current pricing
5. **Create Order**: Invoke OrdersService to create the order
6. **Process Payment**: Trigger payment processing
7. **Initiate Shipping**: Start shipping workflow
8. **Reply to Client**: Return order confirmation

## 2. BPEL Process Definition

### 2.1 Process Structure
```xml
<?xml version="1.0" encoding="UTF-8"?>
<process name="PlaceOrder" 
         targetNamespace="http://globalbooks.com/bpel/placeorder"
         xmlns="http://docs.oasis-open.org/wsbpel/2.0/process/executable"
         xmlns:bpws="http://docs.oasis-open.org/wsbpel/2.0/process/executable"
         xmlns:plnk="http://docs.oasis-open.org/wsbpel/2.0/plnktype"
         xmlns:ns1="http://globalbooks.com/catalog"
         xmlns:ns2="http://globalbooks.com/orders"
         xmlns:ns3="http://globalbooks.com/payments"
         xmlns:ns4="http://globalbooks.com/shipping">

    <!-- Process Variables -->
    <variables>
        <!-- Input/Output Messages -->
        <variable name="orderRequest" messageType="ns2:PlaceOrderRequest"/>
        <variable name="orderResponse" messageType="ns2:PlaceOrderResponse"/>
        
        <!-- Internal Process Variables -->
        <variable name="catalogRequest" messageType="ns1:GetBookByISBNRequest"/>
        <variable name="catalogResponse" messageType="ns1:GetBookByISBNResponse"/>
        <variable name="orderCreateRequest" messageType="ns2:CreateOrderRequest"/>
        <variable name="orderCreateResponse" messageType="ns2:CreateOrderResponse"/>
        <variable name="paymentRequest" messageType="ns3:ProcessPaymentRequest"/>
        <variable name="paymentResponse" messageType="ns3:ProcessPaymentResponse"/>
        <variable name="shippingRequest" messageType="ns4:CreateShipmentRequest"/>
        <variable name="shippingResponse" messageType="ns4:CreateShipmentResponse"/>
        
        <!-- Loop Variables -->
        <variable name="itemIndex" type="xsd:int"/>
        <variable name="totalAmount" type="xsd:decimal"/>
        <variable name="orderItems" type="ns2:OrderItemList"/>
    </variables>
```

### 2.2 Partner Links
```xml
    <!-- Partner Links for External Services -->
    <partnerLinks>
        <!-- Client Interface -->
        <partnerLink name="client" 
                     partnerLinkType="ns2:PlaceOrderPartnerLinkType"
                     myRole="PlaceOrderProvider"
                     partnerRole="PlaceOrderRequester"/>
        
        <!-- Catalog Service -->
        <partnerLink name="catalogService" 
                     partnerLinkType="ns1:CatalogServicePartnerLinkType"
                     partnerRole="CatalogServiceProvider"/>
        
        <!-- Orders Service -->
        <partnerLink name="ordersService" 
                     partnerLinkType="ns2:OrdersServicePartnerLinkType"
                     partnerRole="OrdersServiceProvider"/>
        
        <!-- Payments Service -->
        <partnerLink name="paymentsService" 
                     partnerLinkType="ns3:PaymentsServicePartnerLinkType"
                     partnerRole="PaymentsServiceProvider"/>
        
        <!-- Shipping Service -->
        <partnerLink name="shippingService" 
                     partnerLinkType="ns4:ShippingServicePartnerLinkType"
                     partnerRole="ShippingServiceProvider"/>
    </partnerLinks>
```

## 3. Process Activities

### 3.1 Receive Order Request
```xml
    <!-- Main Process Flow -->
    <sequence name="main">
        <!-- Receive Order Request from Client -->
        <receive name="receiveOrderRequest" 
                 partnerLink="client"
                 portType="ns2:PlaceOrderPortType"
                 operation="placeOrder"
                 variable="orderRequest"
                 createInstance="yes">
            <correlations>
                <correlation set="orderCorrelationSet" initiate="yes"/>
            </correlations>
        </receive>
        
        <!-- Initialize Process Variables -->
        <assign name="initializeVariables">
            <copy>
                <from>0</from>
                <to variable="itemIndex"/>
            </copy>
            <copy>
                <from>0.0</from>
                <to variable="totalAmount"/>
            </copy>
            <copy>
                <from variable="orderRequest" part="order" query="/order/items"/>
                <to variable="orderItems"/>
            </copy>
        </assign>
```

### 3.2 Price Lookup Loop
```xml
        <!-- Loop through order items to get current prices -->
        <while name="priceLookupLoop" condition="bpws:getVariableData('itemIndex') &lt; count(bpws:getVariableData('orderItems'))">
            
            <!-- Prepare Catalog Service Request -->
            <assign name="prepareCatalogRequest">
                <copy>
                    <from variable="orderItems" query="/items/item[bpws:getVariableData('itemIndex')+1]/isbn"/>
                    <to variable="catalogRequest" part="isbn"/>
                </copy>
            </assign>
            
            <!-- Invoke Catalog Service -->
            <invoke name="invokeCatalogService"
                    partnerLink="catalogService"
                    portType="ns1:CatalogServicePortType"
                    operation="getBookByISBN"
                    inputVariable="catalogRequest"
                    outputVariable="catalogResponse">
                <faultHandlers>
                    <catch faultName="ns1:BookNotFoundException">
                        <throw name="throwBookNotFound" 
                               faultName="ns2:BookNotFoundException"
                               faultVariable="bookNotFoundFault"/>
                    </catch>
                </faultHandlers>
            </invoke>
            
            <!-- Update Order Item with Current Price -->
            <assign name="updateItemPrice">
                <copy>
                    <from variable="catalogResponse" part="book" query="/book/price"/>
                    <to variable="orderItems" 
                        query="/items/item[bpws:getVariableData('itemIndex')+1]/unitPrice"/>
                </copy>
                <copy>
                    <from variable="catalogResponse" part="book" query="/book/title"/>
                    <to variable="orderItems" 
                        query="/items/item[bpws:getVariableData('itemIndex')+1]/title"/>
                </copy>
                <copy>
                    <from variable="catalogResponse" part="book" query="/book/author"/>
                    <to variable="orderItems" 
                        query="/items/item[bpws:getVariableData('itemIndex')+1]/author"/>
                </copy>
            </assign>
            
            <!-- Calculate Item Total -->
            <assign name="calculateItemTotal">
                <copy>
                    <from>
                        bpws:getVariableData('orderItems', 
                            '/items/item[bpws:getVariableData("itemIndex")+1]/unitPrice') * 
                        bpws:getVariableData('orderItems', 
                            '/items/item[bpws:getVariableData("itemIndex")+1]/quantity')
                    </from>
                    <to variable="orderItems" 
                        query="/items/item[bpws:getVariableData('itemIndex')+1]/totalPrice"/>
                </copy>
            </assign>
            
            <!-- Update Running Total -->
            <assign name="updateRunningTotal">
                <copy>
                    <from>
                        bpws:getVariableData('totalAmount') + 
                        bpws:getVariableData('orderItems', 
                            '/items/item[bpws:getVariableData("itemIndex")+1]/totalPrice')
                    </from>
                    <to variable="totalAmount"/>
                </copy>
            </assign>
            
            <!-- Increment Item Index -->
            <assign name="incrementIndex">
                <copy>
                    <from>bpws:getVariableData('itemIndex') + 1</from>
                    <to variable="itemIndex"/>
                </copy>
            </assign>
        </while>
```

### 3.3 Create Order
```xml
        <!-- Prepare Order Creation Request -->
        <assign name="prepareOrderRequest">
            <copy>
                <from variable="orderRequest" part="order" query="/order/customerId"/>
                <to variable="orderCreateRequest" part="customerId"/>
            </copy>
            <copy>
                <from variable="orderRequest" part="order" query="/order/customerName"/>
                <to variable="orderCreateRequest" part="customerName"/>
            </copy>
            <copy>
                <from variable="orderRequest" part="order" query="/order/customerEmail"/>
                <to variable="orderCreateRequest" part="customerEmail"/>
            </copy>
            <copy>
                <from variable="orderRequest" part="order" query="/order/shippingAddress"/>
                <to variable="orderCreateRequest" part="shippingAddress"/>
            </copy>
            <copy>
                <from variable="orderRequest" part="order" query="/order/billingAddress"/>
                <to variable="orderCreateRequest" part="billingAddress"/>
            </copy>
            <copy>
                <from variable="orderItems"/>
                <to variable="orderCreateRequest" part="items"/>
            </copy>
            <copy>
                <from variable="totalAmount"/>
                <to variable="orderCreateRequest" part="subtotal"/>
            </copy>
            <copy>
                <from>
                    bpws:getVariableData('totalAmount') * 0.08
                </from>
                <to variable="orderCreateRequest" part="tax"/>
            </copy>
            <copy>
                <from>5.99</from>
                <to variable="orderCreateRequest" part="shipping"/>
            </copy>
            <copy>
                <from>
                    bpws:getVariableData('totalAmount') + 
                    bpws:getVariableData('orderCreateRequest', '/order/tax') + 
                    bpws:getVariableData('orderCreateRequest', '/order/shipping')
                </from>
                <to variable="orderCreateRequest" part="total"/>
            </copy>
        </assign>
        
        <!-- Invoke Orders Service -->
        <invoke name="invokeOrdersService"
                partnerLink="ordersService"
                portType="ns2:OrdersServicePortType"
                operation="createOrder"
                inputVariable="orderCreateRequest"
                outputVariable="orderCreateResponse">
            <faultHandlers>
                <catch faultName="ns2:OrderCreationFailedException">
                    <throw name="throwOrderCreationFailed" 
                           faultName="ns2:OrderCreationFailedException"
                           faultVariable="orderCreationFailedFault"/>
                </catch>
            </faultHandlers>
        </invoke>
```

### 3.4 Process Payment
```xml
        <!-- Prepare Payment Request -->
        <assign name="preparePaymentRequest">
            <copy>
                <from variable="orderCreateResponse" part="orderId"/>
                <to variable="paymentRequest" part="orderId"/>
            </copy>
            <copy>
                <from variable="orderCreateResponse" part="total"/>
                <to variable="paymentRequest" part="amount"/>
            </copy>
            <copy>
                <from variable="orderRequest" part="order" query="/order/paymentMethod"/>
                <to variable="paymentRequest" part="paymentMethod"/>
            </copy>
            <copy>
                <from variable="orderRequest" part="order" query="/order/paymentDetails"/>
                <to variable="paymentRequest" part="paymentDetails"/>
            </copy>
        </assign>
        
        <!-- Invoke Payments Service -->
        <invoke name="invokePaymentsService"
                partnerLink="paymentsService"
                portType="ns3:PaymentsServicePortType"
                operation="processPayment"
                inputVariable="paymentRequest"
                outputVariable="paymentResponse">
            <faultHandlers>
                <catch faultName="ns3:PaymentFailedException">
                    <!-- Compensate order creation -->
                    <compensate name="compensateOrderCreation"/>
                    <throw name="throwPaymentFailed" 
                           faultName="ns2:PaymentFailedException"
                           faultVariable="paymentFailedFault"/>
                </catch>
            </faultHandlers>
        </invoke>
```

### 3.5 Initiate Shipping
```xml
        <!-- Prepare Shipping Request -->
        <assign name="prepareShippingRequest">
            <copy>
                <from variable="orderCreateResponse" part="orderId"/>
                <to variable="shippingRequest" part="orderId"/>
            </copy>
            <copy>
                <from variable="orderRequest" part="order" query="/order/shippingAddress"/>
                <to variable="shippingRequest" part="shippingAddress"/>
            </copy>
            <copy>
                <from variable="orderItems"/>
                <to variable="shippingRequest" part="items"/>
            </copy>
            <copy>
                <from variable="orderRequest" part="order" query="/order/specialInstructions"/>
                <to variable="shippingRequest" part="specialInstructions"/>
            </copy>
        </assign>
        
        <!-- Invoke Shipping Service (Asynchronous) -->
        <invoke name="invokeShippingService"
                partnerLink="shippingService"
                portType="ns4:ShippingServicePortType"
                operation="createShipment"
                inputVariable="shippingRequest"
                outputVariable="shippingResponse">
            <faultHandlers>
                <catch faultName="ns4:ShippingFailedException">
                    <!-- Log shipping failure but don't fail the order -->
                    <log name="logShippingFailure">
                        <logExpression>
                            concat('Shipping failed for order: ', 
                                   bpws:getVariableData('orderCreateResponse', '/order/orderId'))
                        </logExpression>
                    </log>
                </catch>
            </faultHandlers>
        </invoke>
```

### 3.6 Reply to Client
```xml
        <!-- Prepare Response for Client -->
        <assign name="prepareResponse">
            <copy>
                <from variable="orderCreateResponse" part="orderId"/>
                <to variable="orderResponse" part="orderId"/>
            </copy>
            <copy>
                <from variable="orderCreateResponse" part="status"/>
                <to variable="orderResponse" part="status"/>
            </copy>
            <copy>
                <from variable="orderCreateResponse" part="total"/>
                <to variable="orderResponse" part="total"/>
            </copy>
            <copy>
                <from variable="paymentResponse" part="transactionId"/>
                <to variable="orderResponse" part="transactionId"/>
            </copy>
            <copy>
                <from variable="shippingResponse" part="trackingNumber"/>
                <to variable="orderResponse" part="trackingNumber"/>
            </copy>
            <copy>
                <from>concat('Order placed successfully. Order ID: ', 
                             bpws:getVariableData('orderCreateResponse', '/order/orderId'))</from>
                <to variable="orderResponse" part="message"/>
            </copy>
        </assign>
        
        <!-- Reply to Client -->
        <reply name="replyToClient"
               partnerLink="client"
               portType="ns2:PlaceOrderPortType"
               operation="placeOrder"
               variable="orderResponse"/>
    </sequence>
```

## 4. Compensation Handling

### 4.1 Compensation Scope
```xml
    <!-- Compensation Handler for Order Creation -->
    <compensationHandler name="OrderCreationCompensation">
        <invoke name="cancelOrder"
                partnerLink="ordersService"
                portType="ns2:OrdersServicePortType"
                operation="cancelOrder"
                inputVariable="orderCreateResponse">
        </invoke>
    </compensationHandler>
```

### 4.2 Fault Handling
```xml
    <!-- Global Fault Handlers -->
    <faultHandlers>
        <catchAll name="catchAllFaults">
            <log name="logFault">
                <logExpression>
                    concat('Unexpected fault occurred: ', 
                           bpws:getVariableData('fault', '/fault/faultstring'))
                </logExpression>
            </log>
            
            <!-- Send fault response to client -->
            <reply name="replyFault"
                   partnerLink="client"
                   portType="ns2:PlaceOrderPortType"
                   operation="placeOrder"
                   faultName="ns2:OrderProcessingFailedException"/>
        </catchAll>
    </faultHandlers>
```

## 5. Process Variables and Data Types

### 5.1 Message Types
- **PlaceOrderRequest**: Client order request
- **PlaceOrderResponse**: Order confirmation response
- **GetBookByISBNRequest/Response**: Catalog service interaction
- **CreateOrderRequest/Response**: Orders service interaction
- **ProcessPaymentRequest/Response**: Payments service interaction
- **CreateShipmentRequest/Response**: Shipping service interaction

### 5.2 Process Variables
- **itemIndex**: Current item being processed in loop
- **totalAmount**: Running total of order items
- **orderItems**: List of order items with updated prices

## 6. Key Features

### 6.1 Service Orchestration
- **Sequential Processing**: Order validation → Price lookup → Order creation → Payment → Shipping
- **Parallel Processing**: Payment and shipping can be processed concurrently
- **Error Handling**: Comprehensive fault handling with compensation

### 6.2 Business Logic
- **Dynamic Pricing**: Real-time price lookup from catalog service
- **Tax Calculation**: Automatic tax computation (8% rate)
- **Shipping Cost**: Fixed shipping cost ($5.99)
- **Total Calculation**: Automatic total computation

### 6.3 Reliability Features
- **Compensation**: Automatic rollback of order creation if payment fails
- **Fault Tolerance**: Graceful handling of service failures
- **Correlation**: Order tracking throughout the process
- **Logging**: Comprehensive process logging for debugging 