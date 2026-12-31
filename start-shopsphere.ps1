
$ErrorActionPreference = "Stop"

# Resolve project folders relative to this script.
$root = $PSScriptRoot
$backend = Join-Path $root "backend"
$frontend = Join-Path $root "frontend"

# Validate required folders.
if (!(Test-Path $backend) -or !(Test-Path $frontend)) {
    Write-Host "ShopSphere project folders were not found." -ForegroundColor Red
    exit 1
}

Write-Host "Starting ShopSphere backend..." -ForegroundColor Cyan

Set-Location $backend
docker compose up -d

if ($LASTEXITCODE -ne 0) {
    Write-Host "Backend startup failed." -ForegroundColor Red
    exit 1
}

Write-Host "Starting ShopSphere frontend..." -ForegroundColor Cyan

Start-Process powershell.exe -ArgumentList @(
    "-NoExit",
    "-Command",
    "Set-Location '$frontend'; npm run dev"
)

Write-Host ""
Write-Host "ShopSphere startup initiated!" -ForegroundColor Green
Write-Host "Frontend: http://localhost:5173"
Write-Host "Eureka:   http://localhost:8761"