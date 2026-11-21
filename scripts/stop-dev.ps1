# =====================================
# GiftWish Portal - Stop Development Environment
# =====================================

$ProjectRoot = Split-Path -Parent $PSScriptRoot

Write-Host "`n🛑 Stopping GiftWish Development Environment...`n" -ForegroundColor Yellow

Set-Location "$ProjectRoot\docker"

# Stop and remove containers
docker-compose -f docker-compose.dev.yml down

Write-Host "`n✅ All containers stopped successfully!`n" -ForegroundColor Green
Write-Host "To also remove volumes (database data), run:" -ForegroundColor Cyan
Write-Host "docker-compose -f docker/docker-compose.dev.yml down -v`n" -ForegroundColor White
