Write-Host "Building and Deploying Catalog Service in Docker..." -ForegroundColor Green
Write-Host ""

# Step 1: Build the WAR file
Write-Host "1. Building the WAR file..." -ForegroundColor Yellow
try {
    mvn clean package -q
    Write-Host "Build successful! ✅" -ForegroundColor Green
} catch {
    Write-Host "Build failed! ❌" -ForegroundColor Red
    Read-Host "Press Enter to continue"
    exit 1
}

# Step 2: Build Docker image
Write-Host "2. Building Docker image..." -ForegroundColor Yellow
docker build -t catalog-service .

# Step 3: Stop existing container
Write-Host "3. Stopping existing container (if any)..." -ForegroundColor Yellow
docker stop catalog-service 2>$null
docker rm catalog-service 2>$null

# Step 4: Start new container
Write-Host "4. Starting new container..." -ForegroundColor Yellow
docker-compose up -d

Write-Host ""
Write-Host "Catalog Service deployed successfully! 🎉" -ForegroundColor Green
Write-Host "Access at: http://localhost:8080/CatalogService" -ForegroundColor Cyan
Write-Host ""

Read-Host "Press Enter to continue" 