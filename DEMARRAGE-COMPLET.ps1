# ========================================
# SCRIPT DE DEMARRAGE COMPLET TICKETFLOW
# ========================================

Write-Host "================================================" -ForegroundColor Cyan
Write-Host "  DEMARRAGE COMPLET TICKETFLOW" -ForegroundColor Cyan
Write-Host "================================================" -ForegroundColor Cyan
Write-Host ""

# Étape 1: PostgreSQL
Write-Host "ETAPE 1/3: Demarrage PostgreSQL..." -ForegroundColor Yellow
Write-Host ""

cd "$PSScriptRoot\infra"
docker-compose up -d

Write-Host ""
Write-Host "Attente demarrage PostgreSQL (10 secondes)..." -ForegroundColor Gray
Start-Sleep -Seconds 10

# Vérifier PostgreSQL
$postgresOK = docker ps | Select-String -Pattern "ticketflow-postgres-customer"
if ($postgresOK) {
    Write-Host "OK PostgreSQL demarre!" -ForegroundColor Green
} else {
    Write-Host "ERREUR: PostgreSQL non demarre!" -ForegroundColor Red
    exit 1
}

Write-Host ""
Write-Host "================================================" -ForegroundColor Cyan
Write-Host ""

# Étape 2: Services Spring Boot
Write-Host "ETAPE 2/3: Demarrage Services Spring Boot..." -ForegroundColor Yellow
Write-Host ""
Write-Host "IMPORTANT:" -ForegroundColor Red
Write-Host "  - 6 fenetres PowerShell vont s'ouvrir" -ForegroundColor Yellow
Write-Host "  - Chaque fenetre = 1 service" -ForegroundColor Yellow
Write-Host "  - NE PAS FERMER ces fenetres!" -ForegroundColor Yellow
Write-Host "  - Attendre 3-4 minutes que tous les services demarrent" -ForegroundColor Yellow
Write-Host ""

cd $PSScriptRoot

# Config Server
Write-Host "1/6 Demarrage Config Server..." -ForegroundColor Cyan
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd '$PSScriptRoot\services\config-server'; Write-Host 'Config Server' -ForegroundColor Yellow; ..\..\mvnw.cmd spring-boot:run"
Start-Sleep -Seconds 30

# Discovery Server
Write-Host "2/6 Demarrage Discovery Server..." -ForegroundColor Cyan
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd '$PSScriptRoot\services\discovery-server'; Write-Host 'Discovery Server' -ForegroundColor Yellow; ..\..\mvnw.cmd spring-boot:run"
Start-Sleep -Seconds 30

# Event Service
Write-Host "3/6 Demarrage Event Service..." -ForegroundColor Cyan
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd '$PSScriptRoot\services\event-service'; Write-Host 'Event Service' -ForegroundColor Yellow; ..\..\mvnw.cmd spring-boot:run"
Start-Sleep -Seconds 20

# Customer Service
Write-Host "4/6 Demarrage Customer Service..." -ForegroundColor Cyan
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd '$PSScriptRoot\services\customer-service'; Write-Host 'Customer Service' -ForegroundColor Yellow; ..\..\mvnw.cmd spring-boot:run"
Start-Sleep -Seconds 20

# Booking Service
Write-Host "5/6 Demarrage Booking Service..." -ForegroundColor Cyan
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd '$PSScriptRoot\services\booking-service'; Write-Host 'Booking Service' -ForegroundColor Yellow; ..\..\mvnw.cmd spring-boot:run"
Start-Sleep -Seconds 20

# API Gateway
Write-Host "6/6 Demarrage API Gateway..." -ForegroundColor Cyan
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd '$PSScriptRoot\services\api-gateway'; Write-Host 'API Gateway' -ForegroundColor Yellow; ..\..\mvnw.cmd spring-boot:run"
Start-Sleep -Seconds 15

Write-Host ""
Write-Host "Services Spring Boot en cours de demarrage..." -ForegroundColor Green
Write-Host "Attendez 2-3 minutes puis verifiez: http://localhost:8761" -ForegroundColor Yellow
Write-Host ""

Write-Host "================================================" -ForegroundColor Cyan
Write-Host ""

# Étape 3: Remplissage BDD
Write-Host "ETAPE 3/3: Remplissage bases de donnees..." -ForegroundColor Yellow
Write-Host ""
Write-Host "Attente creation tables par Hibernate (60 secondes)..." -ForegroundColor Gray
Start-Sleep -Seconds 60

Write-Host ""
Write-Host "Insertion des donnees de test..." -ForegroundColor Yellow
& "$PSScriptRoot\remplir-postgres.ps1"

Write-Host ""
Write-Host "================================================" -ForegroundColor Green
Write-Host "  DEMARRAGE COMPLET TERMINE" -ForegroundColor Green
Write-Host "================================================" -ForegroundColor Green
Write-Host ""
Write-Host "URLs utiles:" -ForegroundColor Cyan
Write-Host "  - Eureka (Services):    http://localhost:8761" -ForegroundColor White
Write-Host "  - API Gateway:          http://localhost:8080" -ForegroundColor White
Write-Host "  - Frontend:             http://localhost:4200" -ForegroundColor White
Write-Host "  - PgAdmin:              http://localhost:5050" -ForegroundColor White
Write-Host ""
Write-Host "Pages a tester:" -ForegroundColor Cyan
Write-Host "  - My Bookings:          http://localhost:4200/profile/my-bookings" -ForegroundColor White
Write-Host "  - My Tickets:           http://localhost:4200/profile/my-tickets" -ForegroundColor White
Write-Host ""
Write-Host "Verification:" -ForegroundColor Yellow
Write-Host "  1. Ouvrir http://localhost:8761" -ForegroundColor Gray
Write-Host "  2. Verifier que tous les services sont UP" -ForegroundColor Gray
Write-Host "  3. Tester http://localhost:4200" -ForegroundColor Gray
Write-Host ""
