Write-Host "Testing Payments Service API Endpoints" -ForegroundColor Green
Write-Host "=====================================" -ForegroundColor Green
Write-Host ""

Write-Host "1. Testing Health Check..." -ForegroundColor Yellow
try {
    $response = Invoke-RestMethod -Uri "http://localhost:8082/payments/health" -Method Get
    Write-Host "Response: $response" -ForegroundColor Green
} catch {
    Write-Host "Error: $($_.Exception.Message)" -ForegroundColor Red
}
Write-Host ""

Write-Host "2. Testing Get All Payments..." -ForegroundColor Yellow
try {
    $response = Invoke-RestMethod -Uri "http://localhost:8082/payments" -Method Get
    Write-Host "Found $($response.Count) payments" -ForegroundColor Green
    $response | ConvertTo-Json -Depth 3
} catch {
    Write-Host "Error: $($_.Exception.Message)" -ForegroundColor Red
}
Write-Host ""

Write-Host "3. Testing Process Payment (Success Case)..." -ForegroundColor Yellow
$paymentData = @{
    orderId = "TEST-001"
    customerId = "TEST-CUST"
    amount = 50.00
    paymentMethod = "CREDIT_CARD"
    cardNumber = "4111111111111111"
    cardHolderName = "Test User"
    expiryDate = "12/25"
    cvv = "123"
} | ConvertTo-Json

try {
    $response = Invoke-RestMethod -Uri "http://localhost:8082/payments/process" -Method Post -Body $paymentData -ContentType "application/json"
    Write-Host "Payment processed successfully!" -ForegroundColor Green
    $response | ConvertTo-Json -Depth 3
} catch {
    Write-Host "Error: $($_.Exception.Message)" -ForegroundColor Red
}
Write-Host ""

Write-Host "4. Testing Process Payment (Failure Case - Amount > 1000)..." -ForegroundColor Yellow
$paymentData2 = @{
    orderId = "TEST-002"
    customerId = "TEST-CUST"
    amount = 1500.00
    paymentMethod = "CREDIT_CARD"
    cardNumber = "4111111111111111"
    cardHolderName = "Test User"
    expiryDate = "12/25"
    cvv = "123"
} | ConvertTo-Json

try {
    $response = Invoke-RestMethod -Uri "http://localhost:8082/payments/process" -Method Post -Body $paymentData2 -ContentType "application/json"
    Write-Host "Payment processed!" -ForegroundColor Green
    $response | ConvertTo-Json -Depth 3
} catch {
    Write-Host "Error: $($_.Exception.Message)" -ForegroundColor Red
}
Write-Host ""

Write-Host "5. Testing Get Payment by Order ID..." -ForegroundColor Yellow
try {
    $response = Invoke-RestMethod -Uri "http://localhost:8082/payments/order/TEST-001" -Method Get
    Write-Host "Payment found!" -ForegroundColor Green
    $response | ConvertTo-Json -Depth 3
} catch {
    Write-Host "Error: $($_.Exception.Message)" -ForegroundColor Red
}
Write-Host ""

Write-Host "6. Testing Get Payments by Customer ID..." -ForegroundColor Yellow
try {
    $response = Invoke-RestMethod -Uri "http://localhost:8082/payments/customer/TEST-CUST" -Method Get
    Write-Host "Found $($response.Count) payments for customer" -ForegroundColor Green
    $response | ConvertTo-Json -Depth 3
} catch {
    Write-Host "Error: $($_.Exception.Message)" -ForegroundColor Red
}
Write-Host ""

Write-Host "7. Testing Refund Payment..." -ForegroundColor Yellow
try {
    $response = Invoke-RestMethod -Uri "http://localhost:8082/payments/1/refund" -Method Post
    Write-Host "Payment refunded!" -ForegroundColor Green
    $response | ConvertTo-Json -Depth 3
} catch {
    Write-Host "Error: $($_.Exception.Message)" -ForegroundColor Red
}
Write-Host ""

Write-Host "Testing completed!" -ForegroundColor Green
Read-Host "Press Enter to continue" 