# Guide de Démonstration TicketFlow

## 🎯 Configuration initiale (à faire UNE SEULE FOIS)

### 1. Base de données PostgreSQL

Exécuter les scripts SQL dans l'ordre:

```sql
-- 1. Créer les bases de données manquantes
psql -U postgres -f create-missing-databases.sql

-- 2. Ajouter colonnes password et role + créer comptes de test
psql -U postgres -d customer_db -f create-admin-account.sql
```

### 2. Comptes de test créés

**Admin**:
- Email: `admin@ticketflow.com`
- Password: `admin123`
- Role: ADMIN

**Client**:
- Email: `client@ticketflow.com`  
- Password: `client123`
- Role: CLIENT

---

## 🚀 Démarrer l'application

### Backend (dans l'ordre)

```bash
# 1. Discovery Server (Eureka) - Port 8761
cd services/discovery-server
mvn spring-boot:run

# 2. API Gateway - Port 8080
cd services/api-gateway
mvn spring-boot:run

# 3. Customer Service - Port 8081
cd services/customer-service
mvn spring-boot:run

# 4. Event Service - Port 8082
cd services/event-service
mvn spring-boot:run

# 5. Booking Service - Port 8083
cd services/booking-service
mvn spring-boot:run

# 6. Payment Service - Port 8084
cd services/payment-service
mvn spring-boot:run

# 7. Ticket Service - Port 8085
cd services/ticket-service
mvn spring-boot:run
```

### Frontend

```bash
cd ticketflow-frontend
npm start
# Accéder à: http://localhost:65391
```

---

## 📋 Workflow de démonstration

### Partie 1: Authentification

1. **Register** (`/register`):
   - Créer un nouveau compte client
   - Vérifier l'enregistrement réussi

2. **Login** (`/login`):
   - Se connecter avec le compte créé
   - Vérifier que le nom s'affiche dans la navbar

### Partie 2: Consultation événements (CLIENT)

1. **Page d'accueil** (`/`):
   - Voir les événements affichés
   - Filtrer par catégorie (Concert, Théâtre, Sport, etc.)

2. **Liste événements** (`/events`):
   - Voir tous les événements publiés
   - Rechercher un événement

3. **Détail événement** (`/events/:id`):
   - Voir les détails complets
   - Vérifier prix, date, capacité

### Partie 3: Réservation et paiement (CLIENT)

1. **Réserver** (`/booking`):
   - Choisir le nombre de tickets
   - Voir le total calculé
   - Confirmer la réservation

2. **Payer** (`/payment`):
   - Simuler le paiement
   - Voir la confirmation

3. **Mes tickets** (`/profile/my-tickets`):
   - Voir les tickets générés
   - Vérifier QR code
   - Imprimer/télécharger

4. **Mes réservations** (`/profile/my-bookings`):
   - Voir l'historique des réservations

### Partie 4: Administration (ADMIN)

1. **Login Admin**:
   - Se déconnecter
   - Se connecter avec `admin@ticketflow.com` / `admin123`
   - Vérifier que le lien "Admin" apparaît

2. **Liste événements Admin** (`/admin/events`):
   - Voir TOUS les événements (publiés + brouillons)
   - Trier par colonne
   - Filtrer par statut

3. **Créer événement** (`/admin/events/new`):
   - Remplir le formulaire
   - Publier ou sauvegarder en brouillon
   - Vérifier la création

4. **Modifier événement** (`/admin/events/edit/:id`):
   - Modifier les informations
   - Changer le statut published
   - Enregistrer

5. **Actions événement**:
   - Publier/Dépublier
   - Supprimer (soft delete)
   - Supprimer définitivement

---

## ✅ Points à vérifier pendant la démo

### Sécurité
- ✅ Routes admin protégées (redirection si pas ADMIN)
- ✅ Routes profile/booking/payment protégées (redirection login si pas connecté)
- ✅ Tokens JWT stockés et envoyés

### Fonctionnalités
- ✅ Filtrage par catégorie fonctionne
- ✅ Recherche événements fonctionne
- ✅ Réservation calcule le bon total
- ✅ Paiement génère des tickets
- ✅ QR codes affichés sur tickets
- ✅ Admin peut CRUD événements
- ✅ Pagination admin fonctionne

### UI/UX
- ✅ Design cohérent partout
- ✅ Messages d'erreur clairs
- ✅ Loading states affichés
- ✅ Animations smooth
- ✅ Responsive sur mobile

---

## 🐛 Résolution problèmes courants

### Services ne démarrent pas
```bash
# Vérifier Eureka d'abord
curl http://localhost:8761

# Vérifier les logs
mvn spring-boot:run -X
```

### Frontend erreur CORS
- Vérifier que API Gateway est démarré
- Vérifier CorsConfig dans api-gateway

### Login/Register ne fonctionne pas
```bash
# Tester directement l'API
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@ticketflow.com","password":"admin123"}'
```

### Base de données vide
```bash
# Recharger les données de test
psql -U postgres -d event_db -f test-data-events.sql
psql -U postgres -d customer_db -f create-admin-account.sql
```

---

## 📊 Architecture présentée

```
Frontend (Angular)
     ↓
API Gateway :8080
     ↓
╔════════════════════════════╗
║   Discovery Server :8761   ║
╚════════════════════════════╝
     ↓
┌──────────────────────────────┐
│ Customer Service :8081       │
│ Event Service :8082          │
│ Booking Service :8083        │
│ Payment Service :8084        │
│ Ticket Service :8085         │
└──────────────────────────────┘
     ↓
PostgreSQL (6 bases)
```

---

## 🎓 Points à mentionner au prof

1. **Architecture Microservices**:
   - 7 services indépendants
   - Communication via Eureka
   - API Gateway centralisé

2. **Sécurité**:
   - JWT pour authentification
   - BCrypt pour passwords
   - Guards Angular pour protection routes

3. **Frontend moderne**:
   - Angular 18 standalone components
   - RxJS pour reactive programming
   - Guards, Interceptors, Services

4. **Base de données**:
   - PostgreSQL avec 6 bases séparées
   - JPA/Hibernate
   - Migrations gérées

5. **Bonnes pratiques**:
   - DTOs pour validation
   - Exception handlers
   - CORS configuré
   - Code organisé MVC

---

## 🚧 Ce qui reste à faire (après démo)

- Kafka pour notifications asynchrones
- Emails SMTP réels
- Paiement Stripe réel
- QR codes scannables
- Bot Telegram + IA
- Annulation/Remboursement
- Tests unitaires et intégration
