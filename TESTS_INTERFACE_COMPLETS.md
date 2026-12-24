# 🧪 Tests Complets Interface TicketFlow - Demo

## ✅ État Backend
- Gateway : **FONCTIONNE** (port 8080) ✅
- Tous les services : **UP** ✅
- Base de données : **34 événements** existants ✅

---

## 📋 CHECKLIST DE TESTS

### 🔐 1. AUTHENTIFICATION

#### Test 1.1 : Page de Login
- [ ] La page `/login` s'affiche correctement
- [ ] Formulaire email + password visible
- [ ] Bouton "Se connecter" cliquable

#### Test 1.2 : Login ADMIN
**Credentials** : `admin@ticketflow.com` / `admin123`
- [ ] Login réussit sans erreur 404
- [ ] Token JWT reçu et stocké
- [ ] Redirection vers dashboard admin
- [ ] Menu admin visible (Ajouter événement, Gérer événements)

#### Test 1.3 : Login USER
**Credentials** : `user@ticketflow.com` / `user123`
- [ ] Login réussit
- [ ] Redirection vers page d'accueil
- [ ] Menu utilisateur (Mes réservations, Mon profil)

#### Test 1.4 : Inscription nouveau compte
- [ ] Page `/register` accessible
- [ ] Formulaire fonctionne
- [ ] Création compte réussie
- [ ] Login automatique après inscription

---

### 🏠 2. PAGE D'ACCUEIL (Events List)

#### Test 2.1 : Affichage des événements
- [ ] 34 événements s'affichent
- [ ] Cards avec titre, ville, catégorie, prix
- [ ] Images (si présentes) s'affichent
- [ ] Date/heure formatée correctement

#### Test 2.2 : Filtres et recherche
- [ ] Filtre par catégorie (SPORT, MUSIC, THEATRE, CONFERENCE)
- [ ] Filtre par ville
- [ ] Recherche par titre fonctionne
- [ ] Tri par date/prix

#### Test 2.3 : Navigation
- [ ] Clic sur événement → détails
- [ ] Pagination (si > 10 événements)
- [ ] Bouton "Réserver" visible

---

### 🎫 3. DÉTAILS ÉVÉNEMENT

#### Test 3.1 : Page détails
- [ ] Toutes les infos affichées (titre, description, prix, capacité, places disponibles)
- [ ] Image si présente
- [ ] Bouton "Réserver" actif
- [ ] Prix affiché correctement

#### Test 3.2 : Réservation (USER connecté)
- [ ] Sélection nombre de places (1-10)
- [ ] Calcul total automatique
- [ ] Bouton "Confirmer réservation" fonctionne
- [ ] Pas d'erreur 404 ou 500

---

### 🛒 4. PROCESSUS DE RÉSERVATION

#### Test 4.1 : Création réservation
- [ ] Réservation créée avec statut `PENDING_PAYMENT`
- [ ] ID de réservation généré
- [ ] Redirection vers page de paiement

#### Test 4.2 : Page de paiement
- [ ] Résumé de réservation affiché
- [ ] Montant total correct
- [ ] Formulaire de paiement (carte bancaire simulé)
- [ ] Bouton "Payer" actif

#### Test 4.3 : Paiement
- [ ] Paiement simulé réussit
- [ ] Statut réservation passe à `CONFIRMED`
- [ ] Ticket(s) généré(s)
- [ ] Redirection vers page de confirmation

#### Test 4.4 : Confirmation
- [ ] Message de succès
- [ ] Détails de la réservation
- [ ] Bouton "Télécharger ticket" ou "Voir mes réservations"

---

### 📋 5. MES RÉSERVATIONS (User)

#### Test 5.1 : Liste des réservations
- [ ] Toutes les réservations de l'utilisateur affichées
- [ ] Statuts corrects : `PENDING_PAYMENT`, `CONFIRMED`, `CANCELLED`
- [ ] Tri par date (plus récent en premier)

#### Test 5.2 : Détails d'une réservation
- [ ] Clic sur réservation → détails
- [ ] Infos événement + nombre de places + prix total
- [ ] Statut de paiement
- [ ] Bouton "Annuler" (si PENDING_PAYMENT)

#### Test 5.3 : Annulation
- [ ] Bouton "Annuler réservation" fonctionne
- [ ] Confirmation demandée
- [ ] Statut passe à `CANCELLED`
- [ ] Places restituées à l'événement

---

### 👨‍💼 6. DASHBOARD ADMIN

#### Test 6.1 : Accès admin
- [ ] Menu "Dashboard Admin" visible (seulement pour ADMIN/ORGANIZER)
- [ ] Page accessible via `/admin/dashboard`

#### Test 6.2 : Liste des événements (Admin)
- [ ] Tous les événements affichés
- [ ] Boutons "Modifier" et "Supprimer"
- [ ] Statut published/unpublished

#### Test 6.3 : Créer un événement
- [ ] Page `/admin/events/create` accessible
- [ ] Formulaire complet :
  - [ ] Titre (required)
  - [ ] Description
  - [ ] Ville (required)
  - [ ] Catégorie (SPORT, MUSIC, THEATRE, CONFERENCE)
  - [ ] Date/heure (required)
  - [ ] Prix (required, > 0)
  - [ ] Capacité (required, > 0)
  - [ ] Image URL
- [ ] Validation des champs
- [ ] Bouton "Créer" fonctionne
- [ ] Événement créé et affiché dans la liste

#### Test 6.4 : Modifier un événement
- [ ] Bouton "Modifier" sur un événement
- [ ] Formulaire pré-rempli avec les données
- [ ] Modifications sauvegardées
- [ ] Pas d'erreur

#### Test 6.5 : Supprimer un événement
- [ ] Bouton "Supprimer"
- [ ] Confirmation demandée
- [ ] Événement supprimé de la base
- [ ] Pas visible dans la liste

---

### 🔔 7. NOTIFICATIONS (si implémenté)

#### Test 7.1 : Notification réservation
- [ ] Email/notification après réservation confirmée
- [ ] Contient les détails

#### Test 7.2 : Notification annulation
- [ ] Email/notification après annulation

---

### 🎨 8. UI/UX GÉNÉRAL

#### Test 8.1 : Responsive Design
- [ ] Interface adaptée mobile
- [ ] Menus hamburger fonctionnent
- [ ] Cards événements s'adaptent

#### Test 8.2 : Navigation
- [ ] Logo → page d'accueil
- [ ] Menu utilisateur (dropdown)
- [ ] Logout fonctionne (déconnexion + redirection)

#### Test 8.3 : Messages d'erreur
- [ ] Erreurs backend affichées clairement
- [ ] Messages de succès visibles
- [ ] Pas de console errors (F12)

---

## 🐛 ERREURS À IDENTIFIER

### Erreurs Critiques (bloquantes)
1. **404 Not Found** sur endpoints API
2. **401 Unauthorized** sur actions protégées
3. **500 Internal Server Error** backend
4. Réservation ne se crée pas
5. Paiement échoue systématiquement

### Erreurs Moyennes
1. Statuts de réservation incorrects (affichage)
2. Calcul de prix erroné
3. Places disponibles pas mises à jour
4. Images manquantes/cassées
5. Dates mal formatées

### Erreurs Mineures (UI/UX)
1. Boutons disabled à tort
2. Messages de validation manquants
3. Labels mal traduits
4. Alignement CSS
5. Icônes manquantes

---

## 🚀 COMMENT TESTER

### 1. Lancer tous les services
```powershell
.\LANCER_TOUS_SERVICES.ps1
```

### 2. Ouvrir le frontend
```
http://localhost:4200
```

### 3. Tester dans l'ordre
1. Login admin → Créer événement → Vérifier affichage
2. Logout → Login user → Réserver → Payer → Vérifier confirmation
3. Aller dans "Mes réservations" → Vérifier statuts
4. Tester annulation

### 4. Noter TOUTES les erreurs
- Screenshot de l'erreur
- Console browser (F12)
- URL où l'erreur se produit
- Étapes pour reproduire

---

## 📝 RAPPORT D'ERREURS

**Utilisez ce template pour chaque erreur :**

```
## Erreur #X : [Titre court]

**Priorité** : CRITIQUE / MOYENNE / MINEURE

**Page/URL** : 

**Étapes pour reproduire** :
1. 
2. 
3. 

**Résultat attendu** :

**Résultat actuel** :

**Message d'erreur** :
```

**Console (F12)** :
```
[coller logs]
```

**Screenshot** : [si nécessaire]

---

**Date** : 2026-12-24  
**Version** : v0.0.1-SNAPSHOT  
**Environnement** : Local (dev)
