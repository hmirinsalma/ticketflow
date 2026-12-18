@echo off
echo ========================================
echo Demarrage des 3 nouveaux services
echo ========================================
echo.

echo [1/3] Demarrage Payment Service (port 8084)...
start "Payment Service" cmd /k "cd services\payment-service && mvnw spring-boot:run"
timeout /t 3 /nobreak > nul

echo [2/3] Demarrage Ticket Service (port 8085)...
start "Ticket Service" cmd /k "cd services\ticket-service && mvnw spring-boot:run"
timeout /t 3 /nobreak > nul

echo [3/3] Demarrage Notification Service (port 8086)...
start "Notification Service" cmd /k "cd services\notification-service && mvnw spring-boot:run"

echo.
echo ========================================
echo Tous les services sont en cours de demarrage!
echo Attendre 1-2 minutes pour qu'ils soient prets
echo ========================================
pause
