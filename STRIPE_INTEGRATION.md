# Integration Stripe - Artichaut Back

https://docs.stripe.com/checkout/quickstart?lang=java

## Vue d'ensemble

L'intégration Stripe utilise **Stripe Checkout en mode Embedded**. Au lieu de rediriger l'utilisateur vers une page hébergée par Stripe, le front intègre le formulaire de paiement directement dans l'application via le `clientSecret` retourné par le back.

## Configuration

### Variables d'environnement

Ajouter dans le fichier `.env` à la racine du projet :

```env
STRIPE_SECRET_KEY=sk_test_xxxxxxxxxxxxx
STRIPE_WEBHOOK_SECRET=whsec_xxxxxxxxxxxxx
```

- `STRIPE_SECRET_KEY` : clé secrète Stripe (mode test, commence par `sk_test_`)
- `STRIPE_WEBHOOK_SECRET` : secret pour valider les webhooks Stripe (pour usage futur)

Les clés sont disponibles sur le [Dashboard Stripe](https://dashboard.stripe.com/test/apikeys).

## Architecture

L'intégration suit l'architecture hexagonale du projet :

```
PaymentController (adapter/in)
    ↓
PaymentUseCase (port/in)
    ↓
PaymentDomainService (domain/service)
    ↓
PaymentGatewayPort (port/out)
    ↓
StripePaymentAdapter (adapter/out)
    ↓
Stripe API
```

### Fichiers

| Couche | Fichier | Role |
|--------|---------|------|
| Domain | `domain/model/CheckoutSessionResult.java` | Modele de retour (clientSecret + sessionId) |
| Domain | `domain/port/in/payment/PaymentUseCase.java` | Interface use case |
| Domain | `domain/port/out/PaymentGatewayPort.java` | Interface port de sortie |
| Domain | `domain/service/PaymentDomainService.java` | Service metier |
| Adapter In | `adapter/in/web/adapter/PaymentRestAdapter.java` | Controller REST |
| Adapter In | `adapter/in/web/payment/CheckoutRequest.java` | DTO requete |
| Adapter In | `adapter/in/web/payment/CheckoutResponse.java` | DTO reponse |
| Adapter Out | `adapter/out/payment/StripePaymentAdapter.java` | Implementation Stripe |
| Config | `infrastructure/config/BeanConfiguration.java` | Declaration du bean |

## Endpoint

### `POST /api/payment/create-checkout-session`

Cree une session Stripe Checkout en mode embedded et renvoie le `clientSecret` pour initialiser le composant Stripe côté front.

**Authentification requise** : oui (JWT Bearer token)

#### Request body

```json
{
  "amount": 15000,
  "description": "Reservation chambre Deluxe - 2 nuits",
  "returnUrl": "https://monsite.com/reservation/return?session_id={CHECKOUT_SESSION_ID}"
}
```

| Champ | Type | Obligatoire | Description |
|-------|------|-------------|-------------|
| `amount` | int | oui | Montant en **centimes** (15000 = 150.00 EUR) |
| `description` | string | oui | Description affichee sur le formulaire Stripe |
| `returnUrl` | string | oui | URL vers laquelle Stripe redirige après le paiement (succès ou annulation). Le placeholder `{CHECKOUT_SESSION_ID}` est remplacé automatiquement par Stripe. |

#### Response (200 OK)

```json
{
  "clientSecret": "cs_test_..._secret_...",
  "sessionId": "cs_test_..."
}
```

| Champ | Type | Description |
|-------|------|-------------|
| `clientSecret` | string | Secret à passer au composant Stripe Embedded Checkout côté front |
| `sessionId` | string | Identifiant de la session (a stocker pour reference) |

## Flux de paiement

```
1. Le front appelle POST /api/payment/create-checkout-session
2. Le back cree une session Stripe (ui_mode: embedded) et renvoie le clientSecret
3. Le front initialise le composant Stripe avec le clientSecret
4. L'utilisateur paie dans le formulaire embarqué dans la page
5. Stripe redirige vers le returnUrl (avec session_id en query param)
```

## Test avec cURL

```bash
# 1. Se connecter pour obtenir un JWT
TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email": "user@test.com", "password": "password"}' | jq -r '.token')

# 2. Creer une session de paiement
curl -X POST http://localhost:8080/api/payment/create-checkout-session \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "amount": 15000,
    "description": "Reservation chambre Deluxe",
    "returnUrl": "http://localhost:3000/return?session_id={CHECKOUT_SESSION_ID}"
  }'
```

## Cartes de test Stripe

| Numero | Resultat |
|--------|----------|
| `4242 4242 4242 4242` | Paiement reussi |
| `4000 0000 0000 3220` | Authentification 3D Secure requise |
| `4000 0000 0000 9995` | Paiement refuse |

Date d'expiration : n'importe quelle date future. CVC : n'importe quel code a 3 chiffres.

## Evolutions prevues

- **Webhook** : endpoint `POST /api/payment/webhook` pour recevoir les notifications Stripe et mettre a jour le `PaymentStatus` du booking automatiquement
- **Lien booking** : associer le `sessionId` au champ `payementToken` du booking
- **Remboursements** : endpoint pour declencher un remboursement via l'API Stripe