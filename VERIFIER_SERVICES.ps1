# ===================================================================
# Script de vérification - État des services TicketFlow
# ===================================================================

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  VÉRIFICATION TICKETFLOW" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Fonction pour tester un endpoint
function Test-Endpoint {
    param(
        [string]$Name,
        [string]$Url
    )
    
    try {
        $response = Invoke-WebRequest -Uri $Url -TimeoutSec 3 -UseBasicParsing -ErrorAction Stop
        Write-Host "✅ $Name - OK ($($response.StatusCode))" -ForegroundColor Green
        return $true
    } catch {
        Write-Host "❌ $Name - ERREUR" -ForegroundColor Red
        return $false
    }
}

# Vérifier Docker
Write-Host "🔍 Docker Containers:" -ForegroundColor White
docker ps --format "table {{.Names}}\t{{.Status}}" | Select-String -Pattern "postgres|kafka|zookeeper|pgadmin"
Write-Host ""

# Vérifier les services Spring Boot
Write-Host "🔍 Services Spring Boot:" -ForegroundColor White
Test-Endpoint "Config Server   (8888)" "http://localhost:8888/actuator/health"
Start-Sleep -Milliseconds 500
Test-Endpoint "Eureka          (8761)" "http://localhost:8761/actuator/health"
Start-Sleep -Milliseconds 500
Test-Endpoint "Customer Service(8081)" "http://localhost:8081/actuator/health"
Start-Sleep -Milliseconds 500
Test-Endpoint "Event Service   (8082)" "http://localhost:8082/actuator/health"
Start-Sleep -Milliseconds 500
Test-Endpoint "Booking Service (8083)" "http://localhost:8083/actuator/health"
Start-Sleep -Milliseconds 500
Test-Endpoint "Payment Service (8084)" "http://localhost:8084/actuator/health"
Start-Sleep -Milliseconds 500
Test-Endpoint "Ticket Service  (8085)" "http://localhost:8085/actuator/health"
Start-Sleep -Milliseconds 500
Test-Endpoint "API Gateway     (8080)" "http://localhost:8080/actuator/health"

Write-Host ""
Write-Host "🔍 Services enregistrés dans Eureka:" -ForegroundColor White

try {
    $eureka = Invoke-RestMethod -Uri "http://localhost:8761/eureka/apps" -Headers @{"Accept"="application/json"} -ErrorAction Stop
    
    if ($eureka.applications.application) {
        $apps = $eureka.applications.application
        if ($apps -is [array]) {
            foreach ($app in $apps) {
                $status = if ($app.instance.status -eq "UP") { "✅" } else { "❌" }
                Write-Host "$status $($app.name) - $($app.instance.status)" -ForegroundColor $(if ($app.instance.status -eq "UP") { "Green" } else { "Red" })
            }
        } else {
            $status = if ($apps.instance.status -eq "UP") { "✅" } else { "❌" }
            Write-Host "$status $($apps.name) - $($apps.instance.status)" -ForegroundColor $(if ($apps.instance.status -eq "UP") { "Green" } else { "Red" })
        }
    } else {
        Write-Host "⚠️  Aucun service enregistré" -ForegroundColor Yellow
    }
} catch {
    Write-Host "❌ Impossible de contacter Eureka" -ForegroundColor Red
}

Write-Host ""
Write-Host "🔍 Test des routes Gateway:" -ForegroundColor White

# Test auth
try {
    Invoke-RestMethod -Uri "http://localhost:8080/api/v1/auth/test" -Method Get -TimeoutSec 2 -ErrorAction Stop | Out-Null
    Write-Host "✅ Route /api/v1/auth/** fonctionne" -ForegroundColor Green
} catch {
    if ($_.Exception.Response.StatusCode -eq 404) {
        Write-Host "❌ Route /api/v1/auth/** -> 404 (service non routé)" -ForegroundColor Red
    } elseif ($_.Exception.Response.StatusCode -eq 401) {
        Write-Host "✅ Route /api/v1/auth/** fonctionne (401 = authentification requise)" -ForegroundColor Green
    } else {
        Write-Host "⚠️  Route /api/v1/auth/** -> $($_.Exception.Response.StatusCode)" -ForegroundColor Yellow
    }
}

# Test events
try {
    Invoke-RestMethod -Uri "http://localhost:8080/api/v1/events" -Method Get -TimeoutSec 2 -ErrorAction Stop | Out-Null
    Write-Host "✅ Route /api/v1/events/** fonctionne" -ForegroundColor Green
} catch {
    if ($_.Exception.Response.StatusCode -eq 404) {
        Write-Host "❌ Route /api/v1/events/** -> 404 (service non routé)" -ForegroundColor Red
    } else {
        Write-Host "⚠️  Route /api/v1/events/** -> $($_.Exception.Response.StatusCode)" -ForegroundColor Yellow
    }
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  URLS IMPORTANTES" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "🌐 Eureka Dashboard : http://localhost:8761" -ForegroundColor White
Write-Host "🔗 API Gateway      : http://localhost:8080" -ForegroundColor White
Write-Host "📱 Frontend         : http://localhost:4200" -ForegroundColor White
Write-Host "🐘 PgAdmin          : http://localhost:5050" -ForegroundColor White
Write-Host "📊 Kafka UI         : http://localhost:9091" -ForegroundColor White
Write-Host ""
