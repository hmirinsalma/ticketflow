# 📊 GUIDE - REMPLISSAGE BASE DE DONNÉES TICKETFLOW (PostgreSQL)

## 🎯 OBJECTIF

Remplir les bases de données PostgreSQL avec des données de test pour tester les pages **My Bookings** et **My Tickets**.

---

## ⚠️ PRÉREQUIS IMPORTANTS

### 1. Bases de données PostgreSQL démarrées
```powershell
cd C:\Users\XPS\Desktop\jee\ticketflow\infra
docker-compose up -d
```

Vérification:
```powershell
docker ps | Select-String -Pattern "ticketflow-postgres"
```

Vous devriez voir 6 conteneurs PostgreSQL actifs.

### 2. Services Spring Boot démarrés
**IMPORTANT:** Les services Spring Boot créent automatiquement les tables via JPA/Hibernate au démarrage!

```powershell
cd C:\Users\XPS\Desktop\jee\ticketflow
.\start-all-services.ps1
```

Ou manuellement dans l'ordre:
1. Config Server (port 8888) - Attendre 30s
2. Discovery Server (port 8761) - Attendre 30s
3. Event Service (port 8082) - Attendre 20s
4. Customer Service (port 8081) - Attendre 20s
5. Booking Service (port 8083) - Attendre 20s
6. API Gateway (port 8080)

**Vérification Eureka:** http://localhost:8761

---

## 📦 DONNÉES QUI SERONT INSÉRÉES

### ✅ 5 Customers (customer_db - Port 5432)
1. **Salma Hmirin** - ID: 1 (Pour les tests)
2. John Doe - ID: 2
3. Alice Martin - ID: 3
4. Bob Wilson - ID: 4
5. Emma Brown - ID: 5

### ✅ 5 Events (event_db - Port 5433)
1. Concert Rock - Metallica
2. Festival Mawazine 2027
3. Conférence Tech Summit
4. Match Raja vs Wydad
5. Pièce Théâtre - Molière

### ✅ 5 Bookings (booking_db - Port 5434)
- **5 réservations** pour Salma (Customer ID 1)

### ✅ 12 Tickets (ticket_db ou booking_db)
- **12 tickets** pour Salma

---

## 🚀 EXÉCUTION RAPIDE

```powershell
cd C:\Users\XPS\Desktop\jee\ticketflow
.\remplir-postgres.ps1
```

---

## 🚀 MÉTHODE MANUELLE (si script échoue)

### 1. Vérifier conteneurs actifs
```powershell
docker ps | Select-String -Pattern "ticketflow-postgres"
```

### 2. Insérer les customers
```powershell
docker exec -it ticketflow-postgres-customer psql -U ticketflow -d customer_db
```
Puis dans psql:
```sql
INSERT INTO customers (id, email, first_name, last_name, phone, created_at) VALUES
(1, 'salma.hmirin@ticketflow.com', 'Salma', 'Hmirin', '+212600000001', CURRENT_TIMESTAMP);
```

### 3. Insérer les events
```powershell
docker exec -it ticketflow-postgres-event psql -U ticketflow -d event_db
```

### 4. Insérer les bookings
```powershell
docker exec -it ticketflow-postgres-booking psql -U ticketflow -d booking_db
```

---

## ✅ VÉRIFICATION

```powershell
# Vérifier customers
docker exec -it ticketflow-postgres-customer psql -U ticketflow -d customer_db -c "SELECT COUNT(*) FROM customers;"

# Vérifier events
docker exec -it ticketflow-postgres-event psql -U ticketflow -d event_db -c "SELECT COUNT(*) FROM events;"

# Vérifier bookings
docker exec -it ticketflow-postgres-booking psql -U ticketflow -d booking_db -c "SELECT COUNT(*) FROM bookings;"

# Vérifier tickets
docker exec -it ticketflow-postgres-ticket psql -U ticketflow -d ticket_db -c "SELECT COUNT(*) FROM tickets;"
```

---

## 🧪 TESTER L'APPLICATION

### 1. Frontend déjà lancé
✅ Port: http://localhost:4200/

### 2. Accéder aux pages
- **My Bookings:** http://localhost:4200/profile/my-bookings
- **My Tickets:** http://localhost:4200/profile/my-tickets

### 3. Utilisateur de test
L'application utilise un **mock user** avec ID = 1 (Salma)

Résultat attendu:
- ✅ **5 réservations** dans My Bookings
- ✅ **12 tickets** dans My Tickets (avec QR codes)

---

## 📊 ARCHITECTURE DES BASES

| Service | Base de Données | Port | Conteneur |
|---------|-----------------|------|-----------|
| Customer Service | customer_db | 5432 | ticketflow-postgres-customer |
| Event Service | event_db | 5433 | ticketflow-postgres-event |
| Booking Service | booking_db | 5434 | ticketflow-postgres-booking |
| Ticket Service | ticket_db | 5436 | ticketflow-postgres-ticket |

**PgAdmin:** http://localhost:5050
- Email: admin@ticketflow.ma
- Password: admin123

---

## 📊 DÉTAILS DES DONNÉES

### Réservations de Salma (Customer ID 1)

| ID | Événement | Tickets | Prix Total | Statut |
|----|-----------|---------|------------|--------|
| 1 | Concert Metallica | 2 | 1000 DH | CONFIRMED |
| 2 | Tech Summit | 1 | 800 DH | CONFIRMED |
| 3 | Théâtre Molière | 3 | 450 DH | PENDING |
| 4 | Festival Mawazine | 2 | 700 DH | CONFIRMED |
| 5 | Match Raja vs Wydad | 4 | 800 DH | CONFIRMED |

---

## 🔧 TROUBLESHOOTING

### Erreur: "relation does not exist"
➡️ **Cause:** Les services Spring Boot n'ont pas encore créé les tables
➡️ **Solution:** 
1. Lancez TOUS les services Spring Boot
2. Attendez 2-3 minutes
3. Vérifiez les logs (les tables doivent être créées par Hibernate)
4. Puis relancez le script

### Erreur: "Conteneurs PostgreSQL non démarrés"
➡️ **Solution:**
```powershell
cd C:\Users\XPS\Desktop\jee\ticketflow\infra
docker-compose up -d
```

### Erreur: "Erreur lors du chargement des événements"
➡️ **Cause:** Backend (API Gateway) pas lancé
➡️ **Solution:**
```powershell
cd C:\Users\XPS\Desktop\jee\ticketflow
.\start-all-services.ps1
```
Vérifiez http://localhost:8761 (tous services en UP)

### Les données ne s'affichent pas
➡️ Vérifiez dans l'ordre:
1. ✅ PostgreSQL démarré: `docker ps`
2. ✅ Services Spring Boot lancés: http://localhost:8761
3. ✅ Données insérées: commandes de vérification ci-dessus
4. ✅ Frontend lancé: http://localhost:4200
5. ✅ API Gateway répond: http://localhost:8080/api/v1/events

---

## 📝 ORDRE D'EXÉCUTION COMPLET

```powershell
# 1. Démarrer PostgreSQL
cd C:\Users\XPS\Desktop\jee\ticketflow\infra
docker-compose up -d

# 2. Attendre 10 secondes
Start-Sleep -Seconds 10

# 3. Démarrer les services Spring Boot
cd C:\Users\XPS\Desktop\jee\ticketflow
.\start-all-services.ps1

# 4. Attendre que les services créent les tables (2-3 min)
# Vérifier: http://localhost:8761

# 5. Remplir les bases de données
.\remplir-postgres.ps1

# 6. Tester l'application
# Frontend déjà lancé: http://localhost:4200
```

---

**Créé le:** 7 décembre 2026
**Version:** 1.0
**Auteur:** Script automatique
