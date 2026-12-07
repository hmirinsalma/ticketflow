# ✅ REMPLISSAGE BASE DE DONNÉES - RÉSUMÉ

## 📋 SITUATION ACTUELLE

✅ **PostgreSQL:** Démarré (6 conteneurs actifs)
✅ **Frontend:** Lancé sur http://localhost:4200
✅ **Script SQL:** Créé et prêt
❌ **Backend:** Non démarré (services Spring Boot)
❌ **Tables:** N'existent pas encore (créées par Hibernate au démarrage des services)

---

## ⚠️ PROBLÈME ACTUEL

Le screenshot montre: **"Erreur lors du chargement des événements"**

**Cause:** Le backend (API Gateway sur port 8080) n'est pas lancé.

Le frontend essaie d'appeler:
- `http://localhost:8080/api/v1/events` ❌ Ne répond pas
- `http://localhost:8080/api/v1/bookings/customer/1` ❌ Ne répond pas
- `http://localhost:8080/api/v1/tickets/customer/1` ❌ Ne répond pas

---

## 🚀 SOLUTION COMPLÈTE

### OPTION 1: Script automatique (RECOMMANDÉ)
```powershell
cd C:\Users\XPS\Desktop\jee\ticketflow
.\DEMARRAGE-COMPLET.ps1
```

Ce script fait TOUT automatiquement:
1. ✅ Vérifie PostgreSQL
2. ✅ Lance les 6 services Spring Boot (6 fenêtres)
3. ✅ Attend que les tables soient créées
4. ✅ Insère les données de test

**Durée:** ~5 minutes

---

### OPTION 2: Étape par étape

#### Étape 1: PostgreSQL (DÉJÀ FAIT ✅)
```powershell
cd C:\Users\XPS\Desktop\jee\ticketflow\infra
docker-compose up -d
```

#### Étape 2: Lancer les services Spring Boot
```powershell
cd C:\Users\XPS\Desktop\jee\ticketflow
```

**Dans l'ordre strict:**

**A. Config Server (30s d'attente)**
```powershell
cd services\config-server
..\..\mvnw.cmd spring-boot:run
```
Ouvrir un nouveau terminal pour chaque service suivant.

**B. Discovery Server (30s d'attente)**
```powershell
cd services\discovery-server
..\..\mvnw.cmd spring-boot:run
```

**C. Event Service (20s d'attente)**
```powershell
cd services\event-service
..\..\mvnw.cmd spring-boot:run
```

**D. Customer Service (20s d'attente)**
```powershell
cd services\customer-service
..\..\mvnw.cmd spring-boot:run
```

**E. Booking Service (20s d'attente)**
```powershell
cd services\booking-service
..\..\mvnw.cmd spring-boot:run
```

**F. API Gateway**
```powershell
cd services\api-gateway
..\..\mvnw.cmd spring-boot:run
```

#### Étape 3: Vérifier Eureka
Ouvrir: **http://localhost:8761**

Vous devez voir 4 services enregistrés:
- ✅ CUSTOMER-SERVICE
- ✅ EVENT-SERVICE
- ✅ BOOKING-SERVICE
- ✅ API-GATEWAY

#### Étape 4: Remplir la base de données
```powershell
cd C:\Users\XPS\Desktop\jee\ticketflow
.\remplir-postgres.ps1
```

#### Étape 5: Tester
- **My Bookings:** http://localhost:4200/profile/my-bookings
- **My Tickets:** http://localhost:4200/profile/my-tickets

---

## 📊 PORTS UTILISÉS

| Service | Port | URL |
|---------|------|-----|
| PostgreSQL Customer | 5432 | localhost:5432 |
| PostgreSQL Event | 5433 | localhost:5433 |
| PostgreSQL Booking | 5434 | localhost:5434 |
| PostgreSQL Ticket | 5436 | localhost:5436 |
| Config Server | 8888 | http://localhost:8888 |
| Discovery Server (Eureka) | 8761 | http://localhost:8761 |
| Customer Service | 8081 | http://localhost:8081 |
| Event Service | 8082 | http://localhost:8082 |
| Booking Service | 8083 | http://localhost:8083 |
| **API Gateway** | **8080** | **http://localhost:8080** |
| Frontend Angular | 4200 | http://localhost:4200 |
| PgAdmin | 5050 | http://localhost:5050 |

---

## 🎯 DONNÉES DE TEST

Une fois le script exécuté avec succès:

### Customer ID 1 (Salma Hmirin)
**Email:** salma.hmirin@ticketflow.com

**5 Réservations (Bookings):**
1. Concert Metallica - 2 tickets - 1000 DH - CONFIRMED
2. Tech Summit - 1 ticket - 800 DH - CONFIRMED
3. Théâtre Molière - 3 tickets - 450 DH - PENDING
4. Festival Mawazine - 2 tickets - 700 DH - CONFIRMED
5. Match Raja vs Wydad - 4 tickets - 800 DH - CONFIRMED

**12 Tickets:**
- 2 tickets Metallica (TKT-METAL-001-A/B)
- 1 ticket Tech Summit (TKT-TECH-002-A)
- 3 tickets Théâtre (TKT-THEA-003-A/B/C)
- 2 tickets Mawazine (TKT-MAWA-004-A/B)
- 4 tickets Raja (TKT-RAJA-005-A/B/C/D)

Tous avec QR codes via API externe.

---

## ✅ VÉRIFICATION

### 1. Vérifier les conteneurs Docker
```powershell
docker ps
```
Doit afficher 7 conteneurs (6 PostgreSQL + 1 PgAdmin).

### 2. Vérifier Eureka
http://localhost:8761
- Tous les services doivent être en status **UP**

### 3. Vérifier API Gateway
```powershell
curl http://localhost:8080/api/v1/events
```
Doit retourner un JSON avec la liste des événements.

### 4. Vérifier les données
```powershell
# Customers
docker exec -it ticketflow-postgres-customer psql -U ticketflow -d customer_db -c "SELECT COUNT(*) FROM customers;"

# Events
docker exec -it ticketflow-postgres-event psql -U ticketflow -d event_db -c "SELECT COUNT(*) FROM events;"

# Bookings
docker exec -it ticketflow-postgres-booking psql -U ticketflow -d booking_db -c "SELECT COUNT(*) FROM bookings;"
```

### 5. Tester le frontend
- http://localhost:4200/profile/my-bookings (5 réservations)
- http://localhost:4200/profile/my-tickets (12 tickets)

---

## 🔧 TROUBLESHOOTING

### "Erreur lors du chargement des événements"
➡️ Backend non lancé. Exécuter l'étape 2.

### "relation does not exist"
➡️ Tables non créées. Attendre que les services Spring Boot démarrent complètement (2-3 min).

### Port déjà utilisé
```powershell
# Trouver le processus
netstat -ano | findstr :8080

# Tuer le processus
taskkill /PID <PID> /F
```

### Services non enregistrés dans Eureka
➡️ Attendre 30-60 secondes (heartbeat).
➡️ Vérifier les logs des services.

---

## 📝 FICHIERS CRÉÉS

✅ `INSERT_TEST_DATA.sql` - Script SQL avec toutes les données
✅ `remplir-postgres.ps1` - Script automatique PostgreSQL via Docker
✅ `GUIDE_REMPLISSAGE_BDD.md` - Guide complet détaillé
✅ `DEMARRAGE-COMPLET.ps1` - Script tout-en-un
✅ `README-REMPLISSAGE.md` - Ce fichier (résumé)

---

## ⏱️ TEMPS ESTIMÉ

- Lancement PostgreSQL: 30 secondes
- Lancement services Spring Boot: 3-4 minutes
- Remplissage BDD: 10 secondes
- **TOTAL:** ~5 minutes

---

## 🎉 RÉSULTAT FINAL

Frontend affichera:
- **Page Events:** 5 événements
- **Page My Bookings:** 5 réservations de Salma
- **Page My Tickets:** 12 tickets avec QR codes

**Utilisateur de test:** ID = 1 (Salma) - défini dans AuthService en mode mock

---

**Créé le:** 7 décembre 2026  
**Version:** 1.0  
**Pour:** Test pages My Bookings et My Tickets (Salma H)
