# CatalogService WSDL Excerpt

## 1. WSDL Operations

### 1.1 Core Operations
```xml
<wsdl:portType name="CatalogServicePortType">
    <!-- Get book information by ISBN -->
    <wsdl:operation name="getBookByISBN">
        <wsdl:input message="tns:GetBookByISBNRequest"/>
        <wsdl:output message="tns:GetBookByISBNResponse"/>
        <wsdl:fault name="BookNotFoundException" message="tns:BookNotFoundException"/>
    </wsdl:operation>
    
    <!-- Get book availability -->
    <wsdl:operation name="getBookAvailability">
        <wsdl:input message="tns:GetBookAvailabilityRequest"/>
        <wsdl:output message="tns:GetBookAvailabilityResponse"/>
        <wsdl:fault name="BookNotFoundException" message="tns:BookNotFoundException"/>
    </wsdl:operation>
    
    <!-- Search books by criteria -->
    <wsdl:operation name="searchBooks">
        <wsdl:input message="tns:SearchBooksRequest"/>
        <wsdl:output message="tns:SearchBooksResponse"/>
    </wsdl:operation>
    
    <!-- Update book inventory -->
    <wsdl:operation name="updateBookInventory">
        <wsdl:input message="tns:UpdateBookInventoryRequest"/>
        <wsdl:output message="tns:UpdateBookInventoryResponse"/>
        <wsdl:fault name="BookNotFoundException" message="tns:BookNotFoundException"/>
        <wsdl:fault name="InvalidQuantityException" message="tns:InvalidQuantityException"/>
    </wsdl:operation>
</wsdl:portType>
```

## 2. Message Definitions

### 2.1 Request Messages
```xml
<wsdl:message name="GetBookByISBNRequest">
    <wsdl:part name="isbn" type="xs:string"/>
</wsdl:message>

<wsdl:message name="GetBookAvailabilityRequest">
    <wsdl:part name="isbn" type="xs:string"/>
</wsdl:message>

<wsdl:message name="SearchBooksRequest">
    <wsdl:part name="searchCriteria" type="tns:SearchCriteria"/>
</wsdl:message>

<wsdl:message name="UpdateBookInventoryRequest">
    <wsdl:part name="inventoryUpdate" type="tns:InventoryUpdate"/>
</wsdl:message>
```

### 2.2 Response Messages
```xml
<wsdl:message name="GetBookByISBNResponse">
    <wsdl:part name="book" type="tns:Book"/>
</wsdl:message>

<wsdl:message name="GetBookAvailabilityResponse">
    <wsdl:part name="availability" type="tns:BookAvailability"/>
</wsdl:message>

<wsdl:message name="SearchBooksResponse">
    <wsdl:part name="books" type="tns:BookList"/>
</wsdl:message>

<wsdl:message name="UpdateBookInventoryResponse">
    <wsdl:part name="result" type="tns:UpdateResult"/>
</wsdl:message>
```

### 2.3 Fault Messages
```xml
<wsdl:message name="BookNotFoundException">
    <wsdl:part name="fault" type="tns:BookNotFoundException"/>
</wsdl:message>

<wsdl:message name="InvalidQuantityException">
    <wsdl:part name="fault" type="tns:InvalidQuantityException"/>
</wsdl:message>
```

## 3. Type Definitions

### 3.1 Complex Types
```xml
<xs:complexType name="Book">
    <xs:sequence>
        <xs:element name="isbn" type="xs:string"/>
        <xs:element name="title" type="xs:string"/>
        <xs:element name="author" type="xs:string"/>
        <xs:element name="publisher" type="xs:string"/>
        <xs:element name="publicationYear" type="xs:int"/>
        <xs:element name="price" type="xs:decimal"/>
        <xs:element name="category" type="xs:string"/>
        <xs:element name="description" type="xs:string" minOccurs="0"/>
        <xs:element name="inventoryCount" type="xs:int"/>
    </xs:sequence>
</xs:complexType>

<xs:complexType name="BookAvailability">
    <xs:sequence>
        <xs:element name="isbn" type="xs:string"/>
        <xs:element name="available" type="xs:boolean"/>
        <xs:element name="quantity" type="xs:int"/>
        <xs:element name="estimatedDelivery" type="xs:date" minOccurs="0"/>
    </xs:sequence>
</xs:complexType>

<xs:complexType name="SearchCriteria">
    <xs:sequence>
        <xs:element name="title" type="xs:string" minOccurs="0"/>
        <xs:element name="author" type="xs:string" minOccurs="0"/>
        <xs:element name="category" type="xs:string" minOccurs="0"/>
        <xs:element name="minPrice" type="xs:decimal" minOccurs="0"/>
        <xs:element name="maxPrice" type="xs:decimal" minOccurs="0"/>
        <xs:element name="availableOnly" type="xs:boolean" minOccurs="0"/>
    </xs:sequence>
</xs:complexType>

<xs:complexType name="InventoryUpdate">
    <xs:sequence>
        <xs:element name="isbn" type="xs:string"/>
        <xs:element name="quantityChange" type="xs:int"/>
        <xs:element name="reason" type="xs:string"/>
    </xs:sequence>
</xs:complexType>
```

## 4. Binding Configuration

### 4.1 SOAP Binding
```xml
<wsdl:binding name="CatalogServiceBinding" type="tns:CatalogServicePortType">
    <soap:binding style="rpc" transport="http://schemas.xmlsoap.org/soap/http"/>
    
    <wsdl:operation name="getBookByISBN">
        <soap:operation soapAction="getBookByISBN"/>
        <wsdl:input>
            <soap:body use="literal" namespace="http://globalbooks.com/catalog"/>
        </wsdl:input>
        <wsdl:output>
            <soap:body use="literal" namespace="http://globalbooks.com/catalog"/>
        </wsdl:output>
        <wsdl:fault name="BookNotFoundException">
            <soap:fault name="BookNotFoundException" use="literal"/>
        </wsdl:fault>
    </wsdl:operation>
    
    <wsdl:operation name="getBookAvailability">
        <soap:operation soapAction="getBookAvailability"/>
        <wsdl:input>
            <soap:body use="literal" namespace="http://globalbooks.com/catalog"/>
        </wsdl:input>
        <wsdl:output>
            <soap:body use="literal" namespace="http://globalbooks.com/catalog"/>
        </wsdl:output>
    </wsdl:operation>
</wsdl:binding>
```

### 4.2 Service Definition
```xml
<wsdl:service name="CatalogService">
    <wsdl:port name="CatalogServicePort" binding="tns:CatalogServiceBinding">
        <soap:address location="http://localhost:8080/catalog-service/CatalogService"/>
    </wsdl:port>
</wsdl:service>
```

## 5. Key Features

### 5.1 Operation Characteristics
- **getBookByISBN**: Synchronous operation for quick book lookups
- **getBookAvailability**: Real-time inventory status checking
- **searchBooks**: Flexible search with multiple criteria
- **updateBookInventory**: Inventory management with validation

### 5.2 Data Types
- **Primitive Types**: String, int, decimal, boolean, date
- **Complex Types**: Book, BookAvailability, SearchCriteria
- **Fault Handling**: Custom exception types for error scenarios

### 5.3 Binding Features
- **SOAP 1.1**: Standard SOAP protocol support
- **Literal Encoding**: XML schema validation
- **HTTP Transport**: Web-accessible service endpoints 