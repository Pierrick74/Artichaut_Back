# Tests API - Bruno

Collection de tests API pour le backend Artichaut, organisée en séquences.

## Prérequis

- [Bruno](https://www.usebruno.com/) installé
- Le backend lancé sur `localhost:8080`
- MySQL lancé via `docker compose up -d`
- Un compte admin existant en base

## Ouvrir la collection

1. Ouvrir Bruno
2. **Open Collection** → sélectionner le dossier `bruno/`
3. Sélectionner l'environnement **local** en haut à droite

## Configuration

Les variables sont dans `environments/local.bru` :

| Variable | Description |
|----------|-------------|
| `baseUrl` | URL du serveur (défaut: `http://localhost:8080`) |
| `adminEmail` | Email du compte admin |
| `adminPassword` | Mot de passe admin |

Les variables `token`, `bookingId`, `roomTypeId`, `suiteTypeId` sont remplies automatiquement par les scripts.

## Dossiers de tests

### `setup/` — Initialisation des données

A lancer **une seule fois** pour créer les types de chambres et les chambres.

| Seq | Requête | Description |
|-----|---------|-------------|
| 1 | POST `/api/auth/login` | Login admin → stocke `token` |
| 2 | POST `/api/room-types` | Crée type "Double" (120€, 2 pers, 25m²) → stocke `roomTypeId` |
| 3 | POST `/api/room-types` | Crée type "Suite" (250€, 4 pers, 50m²) → stocke `suiteTypeId` |
| 4 | POST `/api/rooms` | Crée chambre 101 (Double) |
| 5 | POST `/api/rooms` | Crée chambre 102 (Double) |
| 6 | POST `/api/rooms` | Crée chambre 201 (Suite) |
| 7 | GET `/api/rooms` | Vérifie que les 3 chambres existent |

### `booking-flow/` — Flux de réservation

Teste le cycle de vie complet d'une réservation.

| Seq | Requête | Résultat attendu |
|-----|---------|-----------------|
| 1 | POST `/api/auth/login` | 200 — stocke `token` |
| 2 | POST `/api/bookings` | 201 — crée un booking "Double" → stocke `bookingId` |
| 3 | GET `/api/bookings/{id}` | 200 — récupère le booking créé |
| 4 | GET `/api/bookings` | 200 — liste avec au moins 1 booking |
| 5 | PATCH `/api/bookings/{id}/payment` | 200 — passe le paiement à CAPTURED |
| 6 | POST `/api/bookings` | 400 — même client mêmes dates = conflit |
| 7 | POST `/api/bookings` | 404 — type de chambre inexistant |
| 8 | DELETE `/api/bookings/{id}` | 204 — supprime le booking |
| 9 | GET `/api/bookings/{id}` | 404 — vérifie la suppression |

## Lancer les tests en séquence

1. Clic droit sur un dossier (ex: `setup/`)
2. **Run Folder**
3. Bruno exécute les requêtes dans l'ordre du `seq`
4. Les variables sont transmises automatiquement entre les requêtes

## Chaînage des variables

Les scripts `post-response` stockent les valeurs retournées par l'API :

```
login → token → utilisé par toutes les requêtes suivantes (auth:bearer)
create room type → roomTypeId → utilisé par create room
create booking → bookingId → utilisé par get, patch, delete
```