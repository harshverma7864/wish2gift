# =====================================
# GiftWish Portal - Development Startup Script
# =====================================
# This script starts all development infrastructure and services

param(
    [switch]$InfraOnly,      # Only start infrastructure (Docker)
    [switch]$SkipInfra,      # Skip infrastructure, only start services
    [switch]$Help
)

$ErrorActionPreference = "Stop"
$ProjectRoot = Split-Path -Parent $PSScriptRoot

function Write-ColorOutput {
    param([string]$Message, [string]$Color = "White")
    Write-Host $Message -ForegroundColor $Color
}

function Show-Banner {
    Write-ColorOutput @"

    ╔═══════════════════════════════════════════════════════════════╗
    ║                                                               ║
    ║   🎁 GiftWish Portal - Development Environment                ║
    ║                                                               ║
    ╚═══════════════════════════════════════════════════════════════╝

"@ "Cyan"
}

function Show-Help {
    Write-ColorOutput @"
Usage: .\start-dev.ps1 [OPTIONS]

Options:
    -InfraOnly    Only start infrastructure (Docker containers)
    -SkipInfra    Skip infrastructure, only start backend services
    -Help         Show this help message

Examples:
    .\start-dev.ps1              # Start everything
    .\start-dev.ps1 -InfraOnly   # Start only Docker containers
    .\start-dev.ps1 -SkipInfra   # Start only backend services

"@ "Yellow"
}

function Start-Infrastructure {
    Write-ColorOutput "`n📦 Starting Infrastructure (Docker)..." "Green"
    
    Set-Location "$ProjectRoot\docker"
    
    # Check if Docker is running
    $dockerStatus = docker info 2>&1
    if ($LASTEXITCODE -ne 0) {
        Write-ColorOutput "❌ Docker is not running. Please start Docker Desktop first." "Red"
        exit 1
    }
    
    # Start containers
    docker-compose -f docker-compose.dev.yml up -d
    
    if ($LASTEXITCODE -eq 0) {
        Write-ColorOutput "✅ Infrastructure started successfully!" "Green"
        Write-ColorOutput @"

Services Available:
    • PostgreSQL:  localhost:5432
    • Redis:       localhost:6379
    • Kafka:       localhost:9092
    • Kafka UI:    http://localhost:8090
    • Prometheus:  http://localhost:9090
    • Grafana:     http://localhost:3000 (admin/admin)
    • Mailhog:     http://localhost:8025

"@ "Cyan"
    } else {
        Write-ColorOutput "❌ Failed to start infrastructure" "Red"
        exit 1
    }
    
    # Wait for services to be healthy
    Write-ColorOutput "⏳ Waiting for services to be ready..." "Yellow"
    Start-Sleep -Seconds 10
}

function Start-BackendServices {
    Write-ColorOutput "`n🚀 Starting Backend Services..." "Green"
    
    Set-Location "$ProjectRoot\backend"
    
    # Build all modules
    Write-ColorOutput "📦 Building Maven modules..." "Yellow"
    mvn clean install -DskipTests
    
    if ($LASTEXITCODE -ne 0) {
        Write-ColorOutput "❌ Maven build failed" "Red"
        exit 1
    }
    
    Write-ColorOutput @"
    
✅ Build successful!

To start individual services, run in separate terminals:

    # Terminal 1 - User Service
    cd backend\user-service
    mvn spring-boot:run

    # Terminal 2 - Event Service (when ready)
    cd backend\event-service
    mvn spring-boot:run

    # And so on for other services...

Or use your IDE to run the services.

"@ "Green"
}

function Show-Summary {
    Write-ColorOutput @"

═══════════════════════════════════════════════════════════════════
                      🎉 Development Environment Ready!
═══════════════════════════════════════════════════════════════════

Next Steps:
1. Start User Service:
   cd backend\user-service && mvn spring-boot:run

2. Start Frontend (in another terminal):
   cd frontend && npm install && npm start

3. Access the application:
   • Frontend:    http://localhost:4200
   • User API:    http://localhost:8081/swagger-ui.html
   • Kafka UI:    http://localhost:8090
   • Grafana:     http://localhost:3000

Happy Coding! 🚀

"@ "Cyan"
}

# ===== Main Script =====

Show-Banner

if ($Help) {
    Show-Help
    exit 0
}

if (-not $SkipInfra) {
    Start-Infrastructure
}

if ($InfraOnly) {
    Write-ColorOutput "`n✅ Infrastructure started. Use -SkipInfra to start services later." "Green"
    exit 0
}

Start-BackendServices
Show-Summary
