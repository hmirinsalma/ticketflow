@echo off
echo ========================================
echo   TICKETFLOW - LANCEMENT AUTOMATIQUE
echo ========================================
echo.

REM Dossier racine du projet
set PROJECT_ROOT=C:\Users\XPS\Desktop\jee\ticketflow

echo [1/9] Lancement Config Server...
start "Config Server (8888)" cmd /k "cd %PROJECT_ROOT%\services\config-server && mvn spring-boot:run"
timeout /t 15 /nobreak

echo [2/9] Lancement Discovery Server (Eureka)...
start "Discovery Server (8761)" cmd /k "cd %PROJECT_ROOT%\services\discovery-server && mvn spring-boot:run"
timeout /t 20 /nobreak

echo [3/9] Lancement Customer Service...
start "Customer Service (8081)" cmd /k "cd %PROJECT_ROOT%\services\customer-service && mvn spring-boot:run"
timeout /t 5 /nobreak

echo [4/9] Lancement Event Service...
start "Event Service (8082)" cmd /k "cd %PROJECT_ROOT%\services\event-service && mvn spring-boot:run"
timeout /t 5 /nobreak

echo [5/9] Lancement Booking Service...
start "Booking Service (8083)" cmd /k "cd %PROJECT_ROOT%\services\booking-service && mvn spring-boot:run"
timeout /t 5 /nobreak

echo [6/9] Lancement Payment Service...
start "Payment Service (8084)" cmd /k "cd %PROJECT_ROOT%\services\payment-service && mvn spring-boot:run"
timeout /t 5 /nobreak

echo [7/9] Lancement Ticket Service...
start "Ticket Service (8085)" cmd /k "cd %PROJECT_ROOT%\services\ticket-service && mvn spring-boot:run"
timeout /t 5 /nobreak

echo [8/9] Lancement API Gateway...
start "API Gateway (8080)" cmd /k "cd %PROJECT_ROOT%\services\api-gateway && mvn spring-boot:run"
timeout /t 10 /nobreak

echo [9/9] Lancement Frontend Angular...
start "Frontend Angular (4200)" cmd /k "cd %PROJECT_ROOT%\..\ticketflow-frontend && ng serve"

echo.
echo ========================================
echo   TOUS LES SERVICES SONT EN COURS DE DEMARRAGE!
echo ========================================
echo.
echo   Config Server:    http://localhost:8888
echo   Eureka:           http://localhost:8761
echo   Customer Service: http://localhost:8081
echo   Event Service:    http://localhost:8082
echo   Booking Service:  http://localhost:8083
echo   Payment Service:  http://localhost:8084
echo   Ticket Service:   http://localhost:8085
echo   API Gateway:      http://localhost:8080
echo   Frontend:         http://localhost:4200
echo.
echo Attendre 3-4 minutes pour que tout demarre...
echo.
pause
