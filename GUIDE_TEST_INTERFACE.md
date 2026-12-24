# 🧪 Guide de Test Interface - TicketFlow

## ✅ GATEWAY RÉPARÉ - Prêt pour les tests !

---

## 🚀 1. Ouvrir l'Interface

### Dans votre navigateur
```
http://localhost:4200
```

### Ouvrir la console développeur (IMPORTANT)
**Appuyez sur F12** pour voir les erreurs JavaScript et les requêtes HTTP

---

## 👤 2. Comptes de Test Disponibles

### Compte ADMIN
- **Email** : `admin@ticketflow.com`
- **Mot de passe** : `admin123`
- **Rôle** : Peut créer/modifier/supprimer des événements

### Compte USER (si existant)
- **Email** : `user@ticketflow.com`
- **Mot de passe** : `user123`
- **Rôle** : Peut réserver des événements

**ℹ️ Si ces comptes n'existent pas**, créez-les via l'inscription ou connectez-vous avec un compte que vous avez créé la semaine dernière.

---

## 📋 3. Scénarios de Test

### ✅ Scénario 1 : Login Admin et Création d'Événement

1. **Aller sur** : http://localhost:4200/login
2. **Se connecter** avec `admin@ticketflow.com` / `admin123`
3. **Vérifier** :
   - ❓ Login réussit-il sans erreur 404 ?
   - ❓ Êtes-vous redirigé vers le dashboard ?
   - ❓ Menu admin visible ?

4. **Créer un nouvel événement** :
   - Cliquer sur "Ajouter événement" ou aller à `/admin/events/create`
   - Remplir le formulaire :
     - Titre : `Test Demo 2026`
     - Ville : `Rabat`
     - Catégorie : `MUSIC`
     - Date : `2027-01-15 20:00`
     - Prix : `250`
     - Capacité : `50`
     - Description : `Événement de test pour la demo`
   - **Cliquer sur "Créer"**
   - **Vérifier** :
     - ❓ Événement créé sans erreur ?
     - ❓ Visible dans la liste des événements ?

---

### ✅ Scénario 2 : Affichage Page d'Accueil

1. **Aller sur** : http://localhost:4200
2. **Vérifier** :
   - ❓ Les 34+ événements s'affichent-ils ?
   - ❓ Les cartes contiennent titre, ville, catégorie, prix, date ?
   - ❓ Les images s'affichent (ou placeholder si pas d'image) ?
   - ❓ Les dates sont-elles formatées correctement ?

3. **Tester les filtres** :
   - Filtrer par catégorie (MUSIC, SPORT, THEATRE...)
   - Rechercher par ville
   - **Vérifier** :
     - ❓ Filtres fonctionnent-ils ?
     - ❓ Résultats corrects ?

---

### ✅ Scénario 3 : Réservation Complète (USER)

1. **Se déconnecter** (si connecté en admin)
2. **Se connecter** avec un compte user (ou créer un nouveau compte)
3. **Choisir un événement** dans la liste
4. **Cliquer sur l'événement** → page détails
5. **Vérifier** :
   - ❓ Toutes les infos sont affichées ?
   - ❓ Bouton "Réserver" visible et actif ?

6. **Faire une réservation** :
   - Choisir nombre de places : `2`
   - **Vérifier** :
     - ❓ Prix total calculé automatiquement (prix × 2) ?
   - Cliquer sur "Réserver" ou "Confirmer"
   - **Vérifier** :
     - ❓ Réservation créée sans erreur 500 ?
     - ❓ Redirigé vers page de paiement ?

7. **Page de paiement** :
   - **Vérifier** :
     - ❓ Résumé de réservation correct ?
     - ❓ Montant total affiché ?
     - ❓ Formulaire de paiement présent ?
   - Remplir les infos bancaires (simulé) :
     - Numéro carte : `4242 4242 4242 4242`
     - Date : `12/25`
     - CVV : `123`
   - Cliquer sur "Payer"
   - **Vérifier** :
     - ❓ Paiement traité sans erreur ?
     - ❓ Message de confirmation ?
     - ❓ Redirigé vers page de confirmation ou "Mes réservations" ?

---

### ✅ Scénario 4 : Mes Réservations

1. **Aller dans "Mes Réservations"** (menu utilisateur)
2. **Vérifier** :
   - ❓ Liste de toutes vos réservations ?
   - ❓ Statuts corrects :
     - `PENDING_PAYMENT` (rouge/orange)
     - `CONFIRMED` (vert)
     - `CANCELLED` (gris)
   - ❓ Détails : événement, date, nombre de places, prix total ?

3. **Tester l'annulation** (si réservation PENDING_PAYMENT) :
   - Cliquer sur "Annuler"
   - Confirmer
   - **Vérifier** :
     - ❓ Statut passe à `CANCELLED` ?
     - ❓ Places restituées à l'événement ?

---

### ✅ Scénario 5 : Gestion Événements (ADMIN)

1. **Se connecter en ADMIN**
2. **Aller dans "Gérer événements"** ou `/admin/events`
3. **Vérifier** :
   - ❓ Liste complète des événements ?
   - ❓ Boutons "Modifier" et "Supprimer" présents ?

4. **Modifier un événement** :
   - Cliquer sur "Modifier" d'un événement
   - Changer le prix : `300`
   - Sauvegarder
   - **Vérifier** :
     - ❓ Modification appliquée ?
     - ❓ Nouveau prix affiché ?

5. **Supprimer un événement** :
   - Cliquer sur "Supprimer"
   - Confirmer
   - **Vérifier** :
     - ❓ Événement supprimé de la liste ?
     - ❓ Pas d'erreur backend ?

---

## 🐛 4. Erreurs à Identifier

### Ouvrez F12 et notez :

#### Console (onglet Console)
- Erreurs JavaScript (en rouge)
- Warnings (en orange)
- Requêtes HTTP échouées (404, 500...)

#### Network (onglet Network/Réseau)
- Requêtes en échec (rouge)
- Temps de réponse longs (> 2s)
- Codes d'erreur (404, 401, 500...)

---

## 📝 5. Comment Reporter les Erreurs

### Pour CHAQUE erreur trouvée, notez :

1. **Numéro** : Erreur #1, #2, #3...
2. **Page/URL** : Ex. `/login`, `/events/45`, `/booking/payment`
3. **Étapes** pour reproduire :
   - Clic sur...
   - Remplir formulaire...
   - Soumettre...
4. **Ce qui devrait se passer** : Ex. "Réservation créée"
5. **Ce qui se passe** : Ex. "Erreur 500 Internal Server Error"
6. **Console F12** : Copier le message d'erreur exact
7. **Screenshot** : Si possible, faire une capture d'écran

---

## 📊 6. Template de Rapport

```markdown
## Erreur #1 : Login admin retourne 401

**Page** : /login
**Priorité** : CRITIQUE

**Étapes** :
1. Ouvrir http://localhost:4200/login
2. Entrer admin@ticketflow.com / admin123
3. Cliquer sur "Se connecter"

**Attendu** : Redirection vers dashboard admin

**Actuel** : Erreur "Invalid credentials" ou 401 Unauthorized

**Console F12** :
```
POST http://localhost:8080/api/v1/auth/login 401 (Unauthorized)
```

**Screenshot** : [si possible]
```

---

## 🎯 7. Priorités

### CRITIQUE (bloque la demo)
- Login ne fonctionne pas
- Événements ne s'affichent pas
- Impossible de réserver
- Paiement échoue systématiquement

### IMPORTANTE (gênant mais contournable)
- Filtres ne fonctionnent pas
- Annulation ne marche pas
- Statuts incorrects
- Calcul prix erroné

### MINEURE (cosmétique)
- Alignement CSS
- Boutons mal stylés
- Labels en anglais au lieu de français
- Images manquantes

---

## ✅ 8. Checklist Finale

Après vos tests, cochez ce qui fonctionne :

- [ ] Login admin
- [ ] Login user
- [ ] Inscription nouveau compte
- [ ] Affichage liste événements
- [ ] Filtres et recherche
- [ ] Détails d'un événement
- [ ] Réservation (création)
- [ ] Page de paiement
- [ ] Paiement simulé
- [ ] Confirmation réservation
- [ ] Liste "Mes réservations"
- [ ] Annulation réservation
- [ ] Création événement (admin)
- [ ] Modification événement (admin)
- [ ] Suppression événement (admin)

---

## 🆘 Si Problème Majeur

Si vous trouvez une erreur CRITIQUE qui bloque tout :

1. **Arrêtez les tests**
2. **Notez l'erreur exacte** (console F12)
3. **Faites un screenshot**
4. **Envoyez-moi les détails** pour correction immédiate

---

**Bon courage pour les tests ! 🚀**  
**N'oubliez pas : F12 pour la console, et notez TOUT ! 📝**
