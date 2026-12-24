# 🚀 Guide de Démarrage - TicketFlow Demo

## ⚠️ IMPORTANT : Ordre de Lancement

L'ordre est **CRITIQUE** pour que le routing fonctionne :

1. **Docker Containers** (PostgreSQL, Kafka, Zookeeper)
2. **Config Server** (port 8888) - attend 15s
3. **Discovery Server / Eureka** (port 8761) - attend 25s
4. **Services métier** (8081-8085) - attendent 8s chacun
5. **API Gateway** (port 8080) - attend 10s
6. **Frontend Angular** (port 4200)

---

## 🎯 Méthode 1 : Lancement Automatique (RECOMMANDÉ)

### Étape 1 : Lancer Docker
```powershell
cd C:\Users\XPS\Desktop\jee\ticketflow
docker-compose up -d
```

Attendez que tous les containers soient `healthy` :
```powershell
docker ps
```

### Étape 2 : Lancer tous les services automatiquement
```powershell
.\LANCER_TOUS_SERVICES.ps1
```

Ce script va :
- ✅ Vérifier que Docker est actif
- ✅ Lancer Config Server et attendre 15s
- ✅ Lancer Eureka et attendre 25s
- ✅ Lancer les 5 services métier avec 8s d'intervalle
- ✅ Lancer Gateway et attendre 10s
- ✅ Vérifier l'enregistrement dans Eureka
- ✅ Lancer le frontend Angular

**⏱️ Temps total : ~2-3 minutes**

### Étape 3 : Vérifier que tout fonctionne
```powershell
.\VERIFIER_SERVICES.ps1
```

Ce script affiche :
- État Docker containers
- État des services Spring Boot
- Services enregistrés dans Eureka
- Test des routes Gateway

---

## 🛠️ Méthode 2 : Lancement Manuel (Débogage)

Si vous avez besoin de déboguer, lancez manuellement dans **9 terminaux séparés** :

### Terminal 1 - Docker
```powershell
cd C:\Users\XPS\Desktop\jee\ticketflow
docker-compose up -d
```

### Terminal 2 - Config Server
```powershell
cd C:\Users\XPS\Desktop\jee\ticketflow\services\config-server
mvn spring-boot:run
```
**⏳ ATTENDEZ 15 secondes**

### Terminal 3 - Discovery Server (Eureka)
```powershell
cd C:\Users\XPS\Desktop\jee\ticketflow\services\discovery-server
mvn spring-boot:run
```
**⏳ ATTENDEZ 25 secondes puis ouvrez http://localhost:8761**

### Terminal 4 - Customer Service
```powershell
cd C:\Users\XPS\Desktop\jee\ticketflow\services\customer-service
mvn spring-boot:run
```
**⏳ ATTENDEZ 8 secondes**

### Terminal 5 - Event Service
```powershell
cd C:\Users\XPS\Desktop\jee\ticketflow\services\event-service
mvn spring-boot:run
```
**⏳ ATTENDEZ 8 secondes**

### Terminal 6 - Booking Service
```powershell
cd C:\Users\XPS\Desktop\jee\ticketflow\services\booking-service
mvn spring-boot:run
```
**⏳ ATTENDEZ 8 secondes**

### Terminal 7 - Payment Service
```powershell
cd C:\Users\XPS\Desktop\jee\ticketflow\services\payment-service
mvn spring-boot:run
```
**⏳ ATTENDEZ 8 secondes**

### Terminal 8 - Ticket Service
```powershell
cd C:\Users\XPS\Desktop\jee\ticketflow\services\ticket-service
mvn spring-boot:run
```
**⏳ ATTENDEZ 8 secondes**

### Terminal 9 - API Gateway
```powershell
cd C:\Users\XPS\Desktop\jee\ticketflow\services\api-gateway
mvn spring-boot:run
```
**⏳ ATTENDEZ 10 secondes**

### Terminal 10 - Frontend Angular
```powershell
cd C:\Users\XPS\Desktop\jee\ticketflow-frontend
npm start
```

---

## 🔍 Vérifications Après Démarrage

### 1. Eureka Dashboard
Ouvrez : **http://localhost:8761**

Vous devez voir **6 services enregistrés** :
- ✅ CUSTOMER-SERVICE
- ✅ EVENT-SERVICE
- ✅ BOOKING-SERVICE
- ✅ PAYMENT-SERVICE
- ✅ TICKET-SERVICE
- ✅ API-GATEWAY

**Si un service manque** : redémarrez-le et attendez 10-20 secondes.

### 2. Gateway Health
Ouvrez : **http://localhost:8080/actuator/health**

Réponse attendue :
```json
{"status":"UP"}
```

### 3. Test des routes
Testez manuellement :
- **Events** : http://localhost:8080/api/v1/events
  - Devrait retourner un JSON (pas de 404)
  
- **Login** : POST http://localhost:8080/api/v1/auth/login
  - Devrait retourner 400 (bad request) ou 401 (pas 404)

### 4. Frontend
Ouvrez : **http://localhost:4200**
- La page d'accueil doit charger les événements
- Le login doit fonctionner (pas de 404)

---

## ❌ Résolution des Problèmes

### Problème : "404 Not Found" sur /api/v1/auth/login

**Cause** : API Gateway ne route pas vers customer-service

**Solutions** :
1. Vérifiez que customer-service est enregistré dans Eureka (http://localhost:8761)
2. Si absent, redémarrez customer-service
3. Vérifiez les logs du Gateway : cherchez "CUSTOMER-SERVICE" dans les logs
4. Redémarrez le Gateway EN DERNIER (après que les services soient UP)

### Problème : "404 Not Found" sur /api/v1/events

**Cause** : API Gateway ne route pas vers event-service

**Solutions** :
1. Vérifiez que event-service est enregistré dans Eureka
2. Si absent, redémarrez event-service
3. Attendez 10-20 secondes pour l'enregistrement

### Problème : Services n'apparaissent pas dans Eureka

**Causes possibles** :
1. Config Server pas démarré → les services ne chargent pas la config Eureka
2. Eureka pas démarré avant les services
3. Délai d'enregistrement (10-30s normal)

**Solutions** :
1. Vérifiez que Config Server tourne (http://localhost:8888/actuator/health)
2. Vérifiez que Eureka tourne (http://localhost:8761)
3. Redémarrez les services APRÈS Config + Eureka
4. Attendez 30 secondes

### Problème : Gateway démarre mais ne découvre pas les services

**Cause** : Gateway démarré AVANT les services → il n'a rien découvert

**Solution** :
1. **Arrêtez le Gateway** (Ctrl+C dans son terminal)
2. Attendez 10-20 secondes
3. Vérifiez Eureka : tous les services doivent être UP
4. **Relancez le Gateway**

---

## 📊 Ports Utilisés

| Service              | Port  | Health Check                     |
|---------------------|-------|----------------------------------|
| Config Server       | 8888  | http://localhost:8888/actuator/health |
| Discovery Server    | 8761  | http://localhost:8761            |
| Customer Service    | 8081  | http://localhost:8081/actuator/health |
| Event Service       | 8082  | http://localhost:8082/actuator/health |
| Booking Service     | 8083  | http://localhost:8083/actuator/health |
| Payment Service     | 8084  | http://localhost:8084/actuator/health |
| Ticket Service      | 8085  | http://localhost:8085/actuator/health |
| API Gateway         | 8080  | http://localhost:8080/actuator/health |
| Frontend Angular    | 4200  | http://localhost:4200            |
| PostgreSQL (x6)     | 5432-5437 | docker ps                    |
| Kafka               | 9092  | docker ps                        |
| Kafka UI            | 9091  | http://localhost:9091            |
| PgAdmin             | 5050  | http://localhost:5050            |

---

## 🎯 Checklist Avant la Demo

- [ ] Docker containers tous `healthy`
- [ ] Config Server UP (8888)
- [ ] Eureka Dashboard accessible (8761)
- [ ] 6 services enregistrés dans Eureka
- [ ] API Gateway UP (8080)
- [ ] Frontend accessible (4200)
- [ ] Login fonctionne (pas de 404)
- [ ] Liste événements charge (pas de 404)
- [ ] Création événement fonctionne
- [ ] Réservation fonctionne
- [ ] Paiement fonctionne

---

## 🆘 Commandes Utiles

### Arrêter tous les services Spring Boot
Faites `Ctrl+C` dans chaque terminal, ou fermez tous les terminaux PowerShell.

### Arrêter Docker
```powershell
docker-compose down
```

### Nettoyer et redémarrer depuis zéro
```powershell
# Arrêter Docker
docker-compose down -v

# Supprimer les volumes (⚠️ EFFACE LES DONNÉES)
docker volume prune -f

# Relancer
docker-compose up -d
.\LANCER_TOUS_SERVICES.ps1
```

### Voir les logs d'un service
Dans le terminal du service, les logs s'affichent en direct.

### Recompiler un service après modification
```powershell
cd services/<nom-service>
mvn clean package -DskipTests
mvn spring-boot:run
```

---

**Bonne demo ! 🎉**
