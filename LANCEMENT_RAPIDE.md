# 🚀 Lancement Rapide - TicketFlow

## ✅ Prérequis
- Docker Desktop lancé
- Containers démarrés : `docker-compose up -d`

## 🎯 Lancer TOUT automatiquement

```powershell
.\LANCER_TOUS_SERVICES.ps1
```

**Ce script lance automatiquement dans l'ordre :**
1. Config Server (8888) - attend 15s
2. Eureka (8761) - attend 25s  
3. Customer, Event, Booking, Payment, Ticket Services - attend 8s chacun
4. API Gateway (8080) - attend 10s
5. Frontend Angular (4200)

**Temps total : ~2-3 minutes**

---

## 🔍 Vérifier l'état

```powershell
.\VERIFIER_SERVICES.ps1
```

Affiche :
- État Docker
- État des services Spring Boot
- Services enregistrés dans Eureka
- Test des routes Gateway

---

## 🌐 URLs Importantes

| Service | URL |
|---------|-----|
| **Frontend** | http://localhost:4200 |
| **API Gateway** | http://localhost:8080 |
| **Eureka Dashboard** | http://localhost:8761 |
| **Config Server** | http://localhost:8888 |
| **Kafka UI** | http://localhost:9091 |
| **PgAdmin** | http://localhost:5050 |

---

## ⚠️ Si ça ne marche pas

1. **Vérifiez Eureka** : http://localhost:8761  
   → Vous devez voir 6 services (CUSTOMER, EVENT, BOOKING, PAYMENT, TICKET, API-GATEWAY)

2. **Si un service manque** :  
   → Redémarrez-le manuellement et attendez 20 secondes

3. **Si Gateway retourne 404** :  
   → Redémarrez Gateway EN DERNIER (après que tous les services soient UP dans Eureka)

4. **Lisez le guide complet** : [GUIDE_DEMARRAGE.md](./GUIDE_DEMARRAGE.md)

---

## 📚 Documentation Complète

- [GUIDE_DEMARRAGE.md](./GUIDE_DEMARRAGE.md) - Guide détaillé avec troubleshooting
- [CORRECTIONS_APPLIQUEES.md](./CORRECTIONS_APPLIQUEES.md) - 15 bugs corrigés
- [BUGS_ET_CORRECTIONS.md](./BUGS_ET_CORRECTIONS.md) - Analyse complète des bugs
