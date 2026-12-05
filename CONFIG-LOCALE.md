# 🔧 Configuration Locale - Guide pour l'équipe

## ⚠️ IMPORTANT

Les fichiers `application.properties` **NE SONT PAS** pushés sur Git (protégés par `.gitignore`).  
Chaque personne doit créer sa propre configuration locale.

---

## 📝 Instructions pour chaque membre de l'équipe

### 1️⃣ **Créer vos configurations locales**

Pour chaque service qui nécessite une base de données, copier le template:

```bash
# Payment Service
cd services/payment-service/src/main/resources
copy application.properties.template application.properties

# Ticket Service
cd services/ticket-service/src/main/resources
copy application.properties.template application.properties

# Notification Service
cd services/notification-service/src/main/resources
copy application.properties.template application.properties
```

### 2️⃣ **Modifier selon votre configuration**

Ouvrez chaque `application.properties` et modifiez:

#### Option A: PostgreSQL Local (comme Hanae)
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/NOM_DB
spring.datasource.username=postgres
spring.datasource.password=VOTRE_MOT_DE_PASSE
```

#### Option B: PostgreSQL Docker
```properties
spring.datasource.url=jdbc:postgresql://localhost:5435/NOM_DB
spring.datasource.username=ticketflow
spring.datasource.password=ticketflow123
```

### 3️⃣ **Créer les bases de données**

Exécutez le script SQL `create-missing-databases.sql` dans pgAdmin:

1. Ouvrir pgAdmin
2. Connexion au serveur PostgreSQL
3. Clic droit sur "Databases" > Query Tool
4. Copier-coller le contenu de `create-missing-databases.sql`
5. Exécuter (F5)

**Bases de données nécessaires:**
- `customer_db` ✅ (déjà créée)
- `event_db` ✅ (déjà créée)
- `booking_db` ✅ (déjà créée)
- `payment_db` ⚠️ (à créer)
- `ticket_db` ⚠️ (à créer)
- `notification_db` ⚠️ (à créer)

---

## 🚀 Services et leurs ports

| Service | Port | Base de données |
|---------|------|-----------------|
| Config Server | 8888 | Aucune |
| Discovery Server | 8761 | Aucune |
| API Gateway | 8080 | Aucune |
| Customer Service | 8081 | customer_db |
| Event Service | 8082 | event_db |
| Booking Service | 8083 | booking_db |
| Payment Service | 8084 | payment_db |
| Ticket Service | 8085 | ticket_db |
| Notification Service | 8086 | notification_db |

---

## ✅ Vérification

Pour vérifier que tout fonctionne:

```bash
# Vérifier Discovery Server
http://localhost:8761

# Vérifier les événements
http://localhost:8080/api/v1/events

# Vérifier un service spécifique
http://localhost:8084/actuator/health
```

---

## 🔒 Sécurité

**NE JAMAIS PUSHER:**
- `application.properties` (déjà protégé)
- Vos mots de passe
- Vos clés API
- Scripts SQL avec données de test

**TOUJOURS PUSHER:**
- `application.properties.template` (fichiers exemples)
- Code source
- Documentation
