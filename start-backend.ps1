# GiftWish Portal - Start Backend Services
# Run this after: docker-compose -f docker-compose.infra.yml up -d

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  GiftWish Portal - Backend Startup    " -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Check Java
$javaVersion = java -version 2>&1 | Select-String "version"
if ($javaVersion) {
    Write-Host "[OK] Java found: $javaVersion" -ForegroundColor Green
} else {
    Write-Host "[ERROR] Java not found! Install Java 17+" -ForegroundColor Red
    exit 1
}

# Check if infrastructure is running
$postgres = docker ps --filter "name=giftwish-postgres" --format "{{.Status}}" 2>$null
if ($postgres -like "*Up*") {
    Write-Host "[OK] PostgreSQL running" -ForegroundColor Green
} else {
    Write-Host "[ERROR] PostgreSQL not running. Run: docker-compose -f docker-compose.infra.yml up -d" -ForegroundColor Red
    exit 1
}

$redis = docker ps --filter "name=giftwish-redis" --format "{{.Status}}" 2>$null
if ($redis -like "*Up*") {
    Write-Host "[OK] Redis running" -ForegroundColor Green
} else {
    Write-Host "[WARN] Redis not running" -ForegroundColor Yellow
}

$kafka = docker ps --filter "name=giftwish-kafka" --format "{{.Status}}" 2>$null
if ($kafka -like "*Up*") {
    Write-Host "[OK] Kafka running" -ForegroundColor Green
} else {
    Write-Host "[WARN] Kafka not running" -ForegroundColor Yellow
}

Write-Host ""
Write-Host "Building backend services..." -ForegroundColor Yellow

Set-Location "$PSScriptRoot\backend"

# Build all services
Write-Host "Running Maven build..." -ForegroundColor Cyan
mvn clean package -DskipTests -q

if ($LASTEXITCODE -ne 0) {
    Write-Host "[ERROR] Maven build failed!" -ForegroundColor Red
    exit 1
}

Write-Host "[OK] Build successful!" -ForegroundColor Green
Write-Host ""
Write-Host "Starting services..." -ForegroundColor Yellow

# Start services in background
$env:SPRING_PROFILES_ACTIVE = "docker"
$env:SPRING_DATASOURCE_URL = "jdbc:postgresql://localhost:5432/giftwish"
$env:SPRING_DATASOURCE_USERNAME = "giftwish"
$env:SPRING_DATASOURCE_PASSWORD = "giftwish123"
$env:SPRING_REDIS_HOST = "localhost"
$env:SPRING_KAFKA_BOOTSTRAP_SERVERS = "localhost:9092"

# Start each service in a new window
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd '$PSScriptRoot\backend\user-service'; java -jar target/*.jar --server.port=8081"
Start-Sleep -Seconds 5

Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd '$PSScriptRoot\backend\event-service'; java -jar target/*.jar --server.port=8082"
Start-Sleep -Seconds 3

Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd '$PSScriptRoot\backend\gift-service'; java -jar target/*.jar --server.port=8083"
Start-Sleep -Seconds 3

Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd '$PSScriptRoot\backend\payment-service'; java -jar target/*.jar --server.port=8084"
Start-Sleep -Seconds 3

Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd '$PSScriptRoot\backend\notification-service'; java -jar target/*.jar --server.port=8085"
Start-Sleep -Seconds 3

Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd '$PSScriptRoot\backend\api-gateway'; java -jar target/*.jar --server.port=8080"

Write-Host ""
Write-Host "========================================" -ForegroundColor Green
Write-Host "  Services Started!                    " -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Green
Write-Host ""
Write-Host "API Gateway:          http://localhost:8080" -ForegroundColor White
Write-Host "User Service:         http://localhost:8081" -ForegroundColor White
Write-Host "Event Service:        http://localhost:8082" -ForegroundColor White
Write-Host "Gift Service:         http://localhost:8083" -ForegroundColor White
Write-Host "Payment Service:      http://localhost:8084" -ForegroundColor White
Write-Host "Notification Service: http://localhost:8085" -ForegroundColor White
Write-Host ""
Write-Host "PostgreSQL:           localhost:5432" -ForegroundColor Gray
Write-Host "Redis:                localhost:6379" -ForegroundColor Gray
Write-Host "Kafka:                localhost:9092" -ForegroundColor Gray
Write-Host ""
