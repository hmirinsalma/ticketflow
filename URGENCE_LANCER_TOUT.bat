@echo off
echo ============================================
echo   LANCEMENT URGENCE TICKETFLOW
echo ============================================
echo.

cd /d "C:\Users\XPS\Desktop\jee\ticketflow"

echo [1/7] Config Server...
start "Config Server" cmd /k "cd services\config-server && mvn spring-boot:run"
timeout /t 15 /nobreak

echo [2/7] Discovery Server (Eureka)...
start "Eureka" cmd /k "cd services\discovery-server && mvn spring-boot:run"
timeout /t 20 /nobreak

echo [3/7] Customer Service...
start "Customer Service" cmd /k "cd services\customer-service && mvn spring-boot:run"
timeout /t 8 /nobreak

echo [4/7] Event Service...
start "Event Service" cmd /k "cd services\event-service && mvn spring-boot:run"
timeout /t 8 /nobreak

echo [5/7] Booking Service...
start "Booking Service" cmd /k "cd services\booking-service && mvn spring-boot:run"
timeout /t 8 /nobreak

echo [6/7] Payment Service...
start "Payment Service" cmd /k "cd services\payment-service && mvn spring-boot:run"
timeout /t 8 /nobreak

echo [7/7] Ticket Service...
start "Ticket Service" cmd /k "cd services\ticket-service && mvn spring-boot:run"
timeout /t 10 /nobreak

echo.
echo ============================================
echo   TOUS LES SERVICES LANCENT
echo ============================================
echo.
echo Attendez 1-2 minutes que tout demarre
echo Puis testez: http://localhost:4200
echo.
pause
