# Artichaut Back

Backend du site de gestion hoteliere. API REST en Java / Spring Boot avec architecture hexagonale.

## Stack

- Java 21
- Spring Boot 3.4.3
- MySQL 8.0
- Maven
- Docker

## Lancer en local

### 1. Demarrer MySQL

```bash
docker compose up -d
```

### 2. Lancer le back

```bash
./mvnw spring-boot:run
```

L'API est accessible sur `http://localhost:8080`.

La doc Swagger est disponible sur `http://localhost:8080/swagger-ui.html`.

### Arreter MySQL

```bash
docker compose down
```

### Lancer les tests
```bash
./mvnw verify
```

## Securite (JWT)

L'API est protegee par des tokens JWT. Seuls les endpoints d'authentification et Swagger sont publics.

### Verification a chaque requete

Le `JwtAuthenticationFilter` intercepte chaque requete et verifie :

1. La **signature** est valide (le token n'a pas ete modifie)
2. Le token n'est **pas expire** (`exp` > maintenant)
3. L'**email** dans le token correspond a un user en base

### Inscription

```
POST /api/auth/signup
Content-Type: application/json

{
  "nameUser": "Jean",
  "surnameUser": "Dupont",
  "emailUser": "jean@example.com",
  "passwordUser": "monMotDePasse"
}
```

Reponse :
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "expiresIn": 3600000
}
```

### Login

```
POST /api/auth/login
Content-Type: application/json

{
  "email": "jean@example.com",
  "password": "monMotDePasse"
}
```

Reponse : meme format que l'inscription.

### Appels authentifies

Ajouter le token dans le header `Authorization` avec le prefixe `Bearer` :

```
GET /api/bookings
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
```

Sans token ou avec un token expire/invalide → `401 Unauthorized`.

### Roles et autorisations

Les roles disponibles sont definis dans `UserRole` :

| Role          | Description                        |
|---------------|------------------------------------|
| `SUPER_ADMIN` | Acces complet                      |
| `ADMIN`       | Gestion de l'hotel                 |
| `EMPLOYEE`    | Employe de l'hotel                 |
| `CLIENT`      | Client                             |

Les routes d'administration sont protegees par `@PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')")`. Un `403 Forbidden` est retourne si le role est insuffisant.

| Routes protegees (ADMIN / SUPER_ADMIN)                        | Routes accessibles (tout utilisateur authentifie)              |
|---------------------------------------------------------------|----------------------------------------------------------------|
| `GET /api/users` et toutes les sous-routes                    |                                                                |
| `POST/PUT/DELETE /api/rooms`                                  | `GET /api/rooms/**`                                            |
| `POST/PUT/DELETE /api/room-types`                             | `GET /api/room-types/**`                                       |
| `GET /api/bookings`, `PUT`, `DELETE`, `PATCH .../payment`     | `POST /api/bookings`, annulation, options, promo, prix, client |
| `POST/PUT/DELETE /api/options`                                | `GET /api/options/**`                                          |
| Toutes les routes `/api/promocodes` sauf `/name/{name}`       | `GET /api/promocodes/name/{name}`                              |
| `POST/PUT/DELETE/PATCH .../publish` sur `/api/news`           | `GET /api/news/**`                                             |

### Compte SUPER_ADMIN par defaut

Un compte `SUPER_ADMIN` est cree automatiquement au premier demarrage si aucun n'existe en base.

| Champ    | Valeur              |
|----------|---------------------|
| Email    | admin@artichaut.com |
| Password | admin1234           |
| Role     | SUPER_ADMIN         |

> **A changer apres le premier demarrage.**

### Changer le role d'un utilisateur

```
PUT /api/users/role/{id}
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
Content-Type: application/json

"ADMIN"
```

### Endpoints publics (sans token)

| Endpoint           | Usage              |
|--------------------|--------------------|
| `/api/auth/**`     | Signup, login      |
| `/swagger-ui/**`   | Documentation      |
| `/v3/api-docs/**`  | Spec OpenAPI       |

## Lombok

Le projet utilise [Lombok](https://projectlombok.org/) pour reduire le boilerplate Java. Il créer du code automatiquement , par emple les getter et setter sans faire des copiers coller 

### Installation IDE

- **IntelliJ** : activer le plugin Lombok dans `Settings > Plugins`, puis cocher `Enable annotation processing` dans `Settings > Build > Compiler > Annotation Processors`
- **VS Code** : installer l'extension `vscjava.vscode-lombok`

### Annotations utilisees

- `@Data` — genere getters, setters, `toString`, `equals`, `hashCode`
- `@Builder` — genere un builder pattern
- `@NoArgsConstructor` / `@AllArgsConstructor` — genere les constructeurs
- `@RequiredArgsConstructor` — constructeur avec les champs `final` (utile pour l'injection de dependances)

## CI/CD

Le pipeline GitLab CI build et pousse l'image Docker automatiquement sur la branche `master`. 
Il l'enregistre dans GITLAB Package Registory
Le déploiement en production est gere par le projet `docker_compose`dans un autre projet