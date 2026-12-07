# ========================================
# Script PowerShell - Remplir PostgreSQL via Docker
# ========================================

Write-Host "================================================" -ForegroundColor Cyan
Write-Host "  REMPLISSAGE POSTGRESQL TICKETFLOW" -ForegroundColor Cyan
Write-Host "================================================" -ForegroundColor Cyan
Write-Host ""

Write-Host "Verification Docker..." -ForegroundColor Yellow
docker ps | Select-String -Pattern "ticketflow-postgres"

if ($LASTEXITCODE -ne 0) {
    Write-Host "ERREUR: Conteneurs PostgreSQL non demarres!" -ForegroundColor Red
    Write-Host "Lancez: docker-compose up -d (dans le dossier infra/)" -ForegroundColor Yellow
    exit 1
}

Write-Host ""
Write-Host "Les conteneurs PostgreSQL sont actifs!" -ForegroundColor Green
Write-Host ""

# Fonction pour exécuter SQL
function Execute-SQL {
    param (
        [string]$Container,
        [string]$Database,
        [string]$SQL
    )
    
    docker exec -i $Container psql -U ticketflow -d $Database -c "$SQL"
}

# Fonction pour importer un fichier SQL
function Import-SQLFile {
    param (
        [string]$Container,
        [string]$Database,
        [string]$File
    )
    
    Get-Content $File | docker exec -i $Container psql -U ticketflow -d $Database
}

Write-Host "================================================" -ForegroundColor Cyan
Write-Host "  INSERTION DES DONNEES" -ForegroundColor Cyan
Write-Host "================================================" -ForegroundColor Cyan
Write-Host ""

# 1. CUSTOMERS (customer_db)
Write-Host "1. Insertion Customers..." -ForegroundColor Yellow
$customersSQL = @"
INSERT INTO customers (id, email, first_name, last_name, phone, created_at) VALUES
(1, 'salma.hmirin@ticketflow.com', 'Salma', 'Hmirin', '+212600000001', CURRENT_TIMESTAMP),
(2, 'john.doe@ticketflow.com', 'John', 'Doe', '+212600000002', CURRENT_TIMESTAMP),
(3, 'alice.martin@ticketflow.com', 'Alice', 'Martin', '+212600000003', CURRENT_TIMESTAMP),
(4, 'bob.wilson@ticketflow.com', 'Bob', 'Wilson', '+212600000004', CURRENT_TIMESTAMP),
(5, 'emma.brown@ticketflow.com', 'Emma', 'Brown', '+212600000005', CURRENT_TIMESTAMP)
ON CONFLICT (id) DO NOTHING;
"@

docker exec -i ticketflow-postgres-customer psql -U ticketflow -d customer_db -c "$customersSQL" 2>&1 | Out-Null
if ($LASTEXITCODE -eq 0) {
    Write-Host "   OK Customers inseres" -ForegroundColor Green
} else {
    Write-Host "   ATTENTION: Verifiez que la table 'customers' existe" -ForegroundColor Red
}

# 2. EVENTS (event_db)
Write-Host "2. Insertion Events..." -ForegroundColor Yellow
$eventsSQL = @"
INSERT INTO events (id, name, description, event_date, location, category, ticket_price, available_tickets, total_tickets, status, image_url, created_at) VALUES
(1, 'Concert Rock - Metallica', 'Concert exceptionnel de Metallica à Casablanca', '2027-02-15 20:00:00', 'Stade Mohammed V, Casablanca', 'CONCERT', 500.00, 1500, 2000, 'AVAILABLE', 'https://picsum.photos/400/300?random=1', CURRENT_TIMESTAMP),
(2, 'Festival Mawazine 2027', 'Le plus grand festival de musique au Maroc', '2027-05-20 18:00:00', 'OLM Souissi, Rabat', 'FESTIVAL', 350.00, 2500, 3000, 'AVAILABLE', 'https://picsum.photos/400/300?random=2', CURRENT_TIMESTAMP),
(3, 'Conférence Tech Summit', 'Conférence sur les nouvelles technologies et IA', '2027-03-10 09:00:00', 'Sofitel Casablanca', 'CONFERENCE', 800.00, 450, 500, 'AVAILABLE', 'https://picsum.photos/400/300?random=3', CURRENT_TIMESTAMP),
(4, 'Match Raja vs Wydad', 'Derby casablancais - Finale Coupe du Trône', '2027-06-25 19:30:00', 'Stade Mohammed V, Casablanca', 'SPORT', 200.00, 5000, 10000, 'AVAILABLE', 'https://picsum.photos/400/300?random=4', CURRENT_TIMESTAMP),
(5, 'Pièce Théâtre - Molière', 'Le Malade Imaginaire par la troupe nationale', '2027-04-05 20:30:00', 'Théâtre Mohammed V, Rabat', 'THEATRE', 150.00, 280, 300, 'AVAILABLE', 'https://picsum.photos/400/300?random=5', CURRENT_TIMESTAMP)
ON CONFLICT (id) DO NOTHING;
"@

docker exec -i ticketflow-postgres-event psql -U ticketflow -d event_db -c "$eventsSQL" 2>&1 | Out-Null
if ($LASTEXITCODE -eq 0) {
    Write-Host "   OK Events inseres" -ForegroundColor Green
} else {
    Write-Host "   ATTENTION: Verifiez que la table 'events' existe" -ForegroundColor Red
}

# 3. BOOKINGS (booking_db)
Write-Host "3. Insertion Bookings..." -ForegroundColor Yellow
$bookingsSQL = @"
INSERT INTO bookings (id, customer_id, event_id, quantity, total_price, booking_date, status, created_at) VALUES
(1, 1, 1, 2, 1000.00, '2026-12-01 10:30:00', 'CONFIRMED', '2026-12-01 10:30:00'),
(2, 1, 3, 1, 800.00, '2026-12-05 14:20:00', 'CONFIRMED', '2026-12-05 14:20:00'),
(3, 1, 5, 3, 450.00, '2026-12-07 09:15:00', 'PENDING', '2026-12-07 09:15:00'),
(4, 1, 2, 2, 700.00, '2026-11-28 16:45:00', 'CONFIRMED', '2026-11-28 16:45:00'),
(5, 1, 4, 4, 800.00, '2026-12-03 11:00:00', 'CONFIRMED', '2026-12-03 11:00:00')
ON CONFLICT (id) DO NOTHING;
"@

docker exec -i ticketflow-postgres-booking psql -U ticketflow -d booking_db -c "$bookingsSQL" 2>&1 | Out-Null
if ($LASTEXITCODE -eq 0) {
    Write-Host "   OK Bookings inseres" -ForegroundColor Green
} else {
    Write-Host "   ATTENTION: Verifiez que la table 'bookings' existe" -ForegroundColor Red
}

# 4. TICKETS (ticket_db ou booking_db selon architecture)
Write-Host "4. Insertion Tickets..." -ForegroundColor Yellow
$ticketsSQL = @"
INSERT INTO tickets (id, booking_id, customer_id, event_id, ticket_code, status, qr_code_url, created_at) VALUES
(1, 1, 1, 1, 'TKT-METAL-001-A', 'ACTIVE', 'https://api.qrserver.com/v1/create-qr-code/?size=200x200&data=TKT-METAL-001-A', '2026-12-01 10:30:05'),
(2, 1, 1, 1, 'TKT-METAL-001-B', 'ACTIVE', 'https://api.qrserver.com/v1/create-qr-code/?size=200x200&data=TKT-METAL-001-B', '2026-12-01 10:30:05'),
(3, 2, 1, 3, 'TKT-TECH-002-A', 'ACTIVE', 'https://api.qrserver.com/v1/create-qr-code/?size=200x200&data=TKT-TECH-002-A', '2026-12-05 14:20:10'),
(4, 3, 1, 5, 'TKT-THEA-003-A', 'ACTIVE', 'https://api.qrserver.com/v1/create-qr-code/?size=200x200&data=TKT-THEA-003-A', '2026-12-07 09:15:12'),
(5, 3, 1, 5, 'TKT-THEA-003-B', 'ACTIVE', 'https://api.qrserver.com/v1/create-qr-code/?size=200x200&data=TKT-THEA-003-B', '2026-12-07 09:15:12'),
(6, 3, 1, 5, 'TKT-THEA-003-C', 'ACTIVE', 'https://api.qrserver.com/v1/create-qr-code/?size=200x200&data=TKT-THEA-003-C', '2026-12-07 09:15:12'),
(7, 4, 1, 2, 'TKT-MAWA-004-A', 'ACTIVE', 'https://api.qrserver.com/v1/create-qr-code/?size=200x200&data=TKT-MAWA-004-A', '2026-11-28 16:45:08'),
(8, 4, 1, 2, 'TKT-MAWA-004-B', 'ACTIVE', 'https://api.qrserver.com/v1/create-qr-code/?size=200x200&data=TKT-MAWA-004-B', '2026-11-28 16:45:08'),
(9, 5, 1, 4, 'TKT-RAJA-005-A', 'ACTIVE', 'https://api.qrserver.com/v1/create-qr-code/?size=200x200&data=TKT-RAJA-005-A', '2026-12-03 11:00:15'),
(10, 5, 1, 4, 'TKT-RAJA-005-B', 'ACTIVE', 'https://api.qrserver.com/v1/create-qr-code/?size=200x200&data=TKT-RAJA-005-B', '2026-12-03 11:00:15'),
(11, 5, 1, 4, 'TKT-RAJA-005-C', 'ACTIVE', 'https://api.qrserver.com/v1/create-qr-code/?size=200x200&data=TKT-RAJA-005-C', '2026-12-03 11:00:15'),
(12, 5, 1, 4, 'TKT-RAJA-005-D', 'ACTIVE', 'https://api.qrserver.com/v1/create-qr-code/?size=200x200&data=TKT-RAJA-005-D', '2026-12-03 11:00:15')
ON CONFLICT (id) DO NOTHING;
"@

# Essayer dans ticket_db d'abord
docker exec -i ticketflow-postgres-ticket psql -U ticketflow -d ticket_db -c "$ticketsSQL" 2>&1 | Out-Null
if ($LASTEXITCODE -eq 0) {
    Write-Host "   OK Tickets inseres (dans ticket_db)" -ForegroundColor Green
} else {
    # Sinon essayer dans booking_db
    docker exec -i ticketflow-postgres-booking psql -U ticketflow -d booking_db -c "$ticketsSQL" 2>&1 | Out-Null
    if ($LASTEXITCODE -eq 0) {
        Write-Host "   OK Tickets inseres (dans booking_db)" -ForegroundColor Green
    } else {
        Write-Host "   ATTENTION: Verifiez que la table 'tickets' existe" -ForegroundColor Red
    }
}

Write-Host ""
Write-Host "================================================" -ForegroundColor Green
Write-Host "  INSERTION TERMINEE" -ForegroundColor Green
Write-Host "================================================" -ForegroundColor Green
Write-Host ""
Write-Host "Donnees inserees:" -ForegroundColor Yellow
Write-Host "  - 5 Customers (ID 1 = Salma)" -ForegroundColor Gray
Write-Host "  - 5 Events" -ForegroundColor Gray
Write-Host "  - 5 Bookings (pour Salma)" -ForegroundColor Gray
Write-Host "  - 12 Tickets (pour Salma)" -ForegroundColor Gray
Write-Host ""
Write-Host "Verification:" -ForegroundColor Yellow
Write-Host "  docker exec -it ticketflow-postgres-customer psql -U ticketflow -d customer_db -c 'SELECT COUNT(*) FROM customers;'" -ForegroundColor Cyan
Write-Host "  docker exec -it ticketflow-postgres-event psql -U ticketflow -d event_db -c 'SELECT COUNT(*) FROM events;'" -ForegroundColor Cyan
Write-Host "  docker exec -it ticketflow-postgres-booking psql -U ticketflow -d booking_db -c 'SELECT COUNT(*) FROM bookings;'" -ForegroundColor Cyan
Write-Host ""
Write-Host "IMPORTANT:" -ForegroundColor Red
Write-Host "  1. Lancez les services Spring Boot: .\start-all-services.ps1" -ForegroundColor Yellow
Write-Host "  2. Attendez que les services creent les tables" -ForegroundColor Yellow
Write-Host "  3. Puis re-executez ce script pour inserer les donnees" -ForegroundColor Yellow
Write-Host ""
