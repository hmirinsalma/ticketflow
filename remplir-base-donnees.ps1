# ========================================
# Script PowerShell - Remplir la base de données TicketFlow
# ========================================

Write-Host "================================================" -ForegroundColor Cyan
Write-Host "  REMPLISSAGE BASE DE DONNÉES TICKETFLOW" -ForegroundColor Cyan
Write-Host "================================================" -ForegroundColor Cyan
Write-Host ""

# Configuration MySQL
$MYSQL_HOST = "localhost"
$MYSQL_PORT = "3306"
$MYSQL_USER = "root"
$MYSQL_PASSWORD = "root"  # Changez si nécessaire
$MYSQL_DATABASE = "ticketflow"

Write-Host "Configuration:" -ForegroundColor Yellow
Write-Host "  Host: $MYSQL_HOST" -ForegroundColor Gray
Write-Host "  Port: $MYSQL_PORT" -ForegroundColor Gray
Write-Host "  Database: $MYSQL_DATABASE" -ForegroundColor Gray
Write-Host ""

# Vérifier si MySQL est installé
Write-Host "Vérification de MySQL..." -ForegroundColor Yellow
$mysqlPath = "mysql"

try {
    $null = Get-Command mysql -ErrorAction Stop
    Write-Host "✅ MySQL trouvé!" -ForegroundColor Green
} catch {
    Write-Host "❌ MySQL n'est pas installé ou pas dans le PATH!" -ForegroundColor Red
    Write-Host ""
    Write-Host "Options alternatives:" -ForegroundColor Yellow
    Write-Host "1. Installer MySQL: https://dev.mysql.com/downloads/mysql/" -ForegroundColor Gray
    Write-Host "2. Utiliser Docker: docker exec -it mysql mysql -uroot -proot ticketflow < INSERT_TEST_DATA.sql" -ForegroundColor Gray
    Write-Host "3. Utiliser phpMyAdmin ou MySQL Workbench manuellement" -ForegroundColor Gray
    exit 1
}

Write-Host ""
Write-Host "Exécution du script SQL..." -ForegroundColor Yellow

# Exécuter le script SQL
try {
    $sqlFile = Join-Path $PSScriptRoot "INSERT_TEST_DATA.sql"
    
    if (-not (Test-Path $sqlFile)) {
        Write-Host "❌ Fichier INSERT_TEST_DATA.sql introuvable!" -ForegroundColor Red
        exit 1
    }

    # Méthode 1: Via fichier
    $command = "mysql -h$MYSQL_HOST -P$MYSQL_PORT -u$MYSQL_USER -p$MYSQL_PASSWORD $MYSQL_DATABASE"
    
    Write-Host "Commande: cat INSERT_TEST_DATA.sql | $command" -ForegroundColor Gray
    Write-Host ""
    
    Get-Content $sqlFile | & mysql -h $MYSQL_HOST -P $MYSQL_PORT -u $MYSQL_USER "-p$MYSQL_PASSWORD" $MYSQL_DATABASE 2>&1
    
    if ($LASTEXITCODE -eq 0) {
        Write-Host ""
        Write-Host "================================================" -ForegroundColor Green
        Write-Host "  ✅ BASE DE DONNÉES REMPLIE AVEC SUCCÈS!" -ForegroundColor Green
        Write-Host "================================================" -ForegroundColor Green
        Write-Host ""
        Write-Host "Données insérées:" -ForegroundColor Yellow
        Write-Host "  ✅ 5 Customers (utilisateurs)" -ForegroundColor Gray
        Write-Host "  ✅ 10 Events (événements)" -ForegroundColor Gray
        Write-Host "  ✅ 10 Bookings (réservations)" -ForegroundColor Gray
        Write-Host "  ✅ 18 Tickets (tickets individuels)" -ForegroundColor Gray
        Write-Host ""
        Write-Host "Utilisateur de test:" -ForegroundColor Yellow
        Write-Host "  Email: salma.hmirin@ticketflow.com" -ForegroundColor Cyan
        Write-Host "  ID: 1" -ForegroundColor Cyan
        Write-Host "  Bookings: 5 réservations" -ForegroundColor Cyan
        Write-Host "  Tickets: 12 tickets" -ForegroundColor Cyan
        Write-Host ""
        Write-Host "Testez maintenant:" -ForegroundColor Yellow
        Write-Host "  1. http://localhost:4200/profile/my-bookings" -ForegroundColor Cyan
        Write-Host "  2. http://localhost:4200/profile/my-tickets" -ForegroundColor Cyan
        Write-Host ""
    } else {
        Write-Host ""
        Write-Host "❌ Erreur lors de l'exécution du script SQL!" -ForegroundColor Red
        Write-Host "Vérifiez:" -ForegroundColor Yellow
        Write-Host "  1. MySQL est démarré" -ForegroundColor Gray
        Write-Host "  2. Les identifiants sont corrects" -ForegroundColor Gray
        Write-Host "  3. La base de données 'ticketflow' existe" -ForegroundColor Gray
    }
    
} catch {
    Write-Host ""
    Write-Host "❌ Erreur: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host ""
Write-Host "================================================" -ForegroundColor Cyan
