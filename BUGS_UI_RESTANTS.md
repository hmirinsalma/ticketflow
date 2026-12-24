# 🐛 Bugs UI Restants - 24 Décembre 2026

## ✅ PROBLÈMES RÉSOLUS

1. ✅ **CORS dupliqué** - Résolu (4 sources supprimées)
2. ✅ **Gateway routing** - Fonctionne
3. ✅ **Login** - Fonctionne (admin@ticketflow.com)
4. ✅ **Page d'accueil** - 34 événements chargés
5. ✅ **Admin events** - 35 événements visibles

---

## 🔴 BUGS CRITIQUES À CORRIGER

### Bug #1: 500 Error sur pagination événements
**URL** : `GET /api/v1/events/paged?page=0&size=12&category=SPORT`  
**Status** : 500 Internal Server Error  
**Impact** : Filtres par catégorie ne fonctionnent pas  

**Cause probable** :
- Endpoint `/api/v1/events/paged` n'existe pas dans Event Service
- Ou méthode de pagination crashe

**Solution** :
1. Vérifier si EventController a l'endpoint `/paged`
2. Si absent, créer l'endpoint avec pagination Spring
3. Ou modifier le frontend pour utiliser `/api/v1/events` sans pagination

---

### Bug #2: 403 Forbidden sur liste clients admin
**URL** : `GET /api/v1/customers`  
**Status** : 403 Forbidden  
**Impact** : Admin ne peut pas voir la liste des clients  

**Cause probable** :
- SecurityConfig du Customer Service bloque cet endpoint
- Rôle ADMIN pas reconnu
- JWT token pas envoyé ou invalide

**Solution** :
1. Vérifier SecurityConfig.java du Customer Service
2. Autoriser `/api/v1/customers` pour le rôle ADMIN
3. Vérifier que le token JWT contient bien le rôle ADMIN

---

## ⚠️ BUGS MINEURS

### Bug #3: Image icons 404
**Erreur** : `assets/icons/icon-192x192.png` - 404 Not Found  
**Impact** : Icône PWA manquante (cosmétique)  
**Solution** : Créer ou retirer la référence dans manifest.json

---

## 📊 FONCTIONNALITÉS À TESTER

### ✅ Testées et OK
- [x] Login admin
- [x] Page d'accueil (liste événements)
- [x] Admin dashboard (liste événements)
- [x] Top 3 événements vendus

### ⏳ À Tester
- [ ] Filtres par catégorie (SPORT, MUSIC, etc.)
- [ ] Création événement (admin)
- [ ] Modification événement (admin)
- [ ] Suppression événement (admin)
- [ ] Réservation événement (user)
- [ ] Paiement
- [ ] Génération ticket
- [ ] Mes réservations (user)
- [ ] Annulation réservation

---

## 🎯 PRIORITÉS POUR LA DEMO

### CRITIQUE (à corriger maintenant)
1. **Pagination événements** (500 error)
2. **Accès admin aux clients** (403 error)

### IMPORTANTE (si temps)
3. Création événement (admin)
4. Réservation + paiement (user)

### MINEURE (cosmétique)
5. Icônes manquantes

---

**Créé le** : 2026-12-24 à 13:45 UTC  
**Demo** : 2026-12-25 (DEMAIN)  
**Temps restant** : ~18 heures
