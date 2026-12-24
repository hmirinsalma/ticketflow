# ===================================================================
# Script de lancement automatique - TicketFlow Demo
# ===================================================================

$ErrorActionPreference = "Continue"
$baseDir = "C:\Users\XPS\Desktop\jee\ticketflow"

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  LANCEMENT TICKETFLOW - DEMO" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Fonction pour lancer un service en arrière-plan
function Start-Service {
    param(
        [string]$ServiceName,
        [string]$ServicePath,
        [int]$WaitSeconds,
        [string]$Color = "Yellow"
    )
    
    Write-Host "[$(Get-Date -Format 'HH:mm:ss')] 🚀 Lancement de $ServiceName..." -ForegroundColor $Color
    
    $fullPath = Join-Path $baseDir $ServicePath
    
    Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd '$fullPath'; Write-Host '=== $ServiceName ===' -ForegroundColor $Color; mvn spring-boot:run"
    
    if ($WaitSeconds -gt 0) {
        Write-Host "   ⏳ Attente de $WaitSeconds secondes..." -ForegroundColor Gray
        Start-Sleep -Seconds $WaitSeconds
    }
}

# Vérifier que Docker est lancé
Write-Host "🔍 Vérification de Docker..." -ForegroundColor White
$dockerRunning = docker ps 2>$null
if ($LASTEXITCODE -ne 0) {
    Write-Host "❌ Docker n'est pas lancé ! Lancez 'docker-compose up -d' d'abord." -ForegroundColor Red
    exit 1
}
Write-Host "✅ Docker actif" -ForegroundColor Green
Write-Host ""

# 1. Config Server (PREMIER - attend 15s)
Start-Service "Config Server" "services\config-server" 15 "Magenta"

# 2. Discovery Server / Eureka (DEUXIÈME - attend 25s pour démarrage complet)
Start-Service "Discovery Server (Eureka)" "services\discovery-server" 25 "Cyan"

# 3. Services métier (attente 8s chacun pour enregistrement Eureka)
Start-Service "Customer Service" "services\customer-service" 8 "Green"
Start-Service "Event Service" "services\event-service" 8 "Green"
Start-Service "Booking Service" "services\booking-service" 8 "Green"
Start-Service "Payment Service" "services\payment-service" 8 "Green"
Start-Service "Ticket Service" "services\ticket-service" 8 "Green"

# 4. API Gateway (DERNIER - attend 10s)
Start-Service "API Gateway" "services\api-gateway" 10 "Yellow"

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  SERVICES EN COURS DE DÉMARRAGE" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "🌐 Eureka Dashboard : http://localhost:8761" -ForegroundColor White
Write-Host "🔗 API Gateway      : http://localhost:8080" -ForegroundColor White
Write-Host "⚙️  Config Server    : http://localhost:8888" -ForegroundColor White
Write-Host ""
Write-Host "⏳ Attente de 30 secondes pour stabilisation complète..." -ForegroundColor Gray
Start-Sleep -Seconds 30

Write-Host ""
Write-Host "🎯 Vérification des services enregistrés dans Eureka..." -ForegroundColor Cyan
try {
    $eurekaApps = Invoke-RestMethod -Uri "http://localhost:8761/eureka/apps" -Headers @{"Accept"="application/json"} -ErrorAction SilentlyContinue
    
    if ($eurekaApps.applications.application) {
        Write-Host "✅ Services enregistrés :" -ForegroundColor Green
        foreach ($app in $eurekaApps.applications.application) {
            $name = $app.name
            $instances = if ($app.instance -is [array]) { $app.instance.Count } else { 1 }
            Write-Host "   - $name ($instances instance(s))" -ForegroundColor White
        }
    } else {
        Write-Host "⚠️  Aucun service enregistré pour le moment. Attendez encore 20-30 secondes." -ForegroundColor Yellow
    }
} catch {
    Write-Host "⚠️  Impossible de contacter Eureka. Vérifiez http://localhost:8761" -ForegroundColor Yellow
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  LANCEMENT DU FRONTEND" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

$frontendPath = "C:\Users\XPS\Desktop\jee\ticketflow-frontend"
Write-Host "🚀 Lancement du frontend Angular..." -ForegroundColor Magenta
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd '$frontendPath'; Write-Host '=== FRONTEND ANGULAR ===' -ForegroundColor Magenta; npm start"

Write-Host ""
Write-Host "========================================" -ForegroundColor Green
Write-Host "  ✅ TICKETFLOW DÉMARRÉ" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Green
Write-Host ""
Write-Host "📱 Frontend : http://localhost:4200" -ForegroundColor White
Write-Host "🔗 API      : http://localhost:8080" -ForegroundColor White
Write-Host "🌐 Eureka   : http://localhost:8761" -ForegroundColor White
Write-Host ""
Write-Host "👉 Attendez 1-2 minutes que tous les services soient complètement démarrés." -ForegroundColor Yellow
Write-Host "👉 Vérifiez Eureka pour confirmer que tous les services sont UP." -ForegroundColor Yellow
Write-Host ""
Write-Host "Appuyez sur une touche pour fermer ce terminal..." -ForegroundColor Gray
$null = $Host.UI.RawUI.ReadKey("NoEcho,IncludeKeyDown")
