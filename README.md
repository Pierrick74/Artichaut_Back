# Artichaut Back

Backend du site de gestion hoteliere. API REST en Java / Spring Boot avec architecture hexagonale.

## Stack

- Java 21
- Spring Boot 4.0.1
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

## CI/CD

Le pipeline GitLab CI build et pousse l'image Docker automatiquement sur la branche `master`. 
Le deploiement en production est gere par le projet `docker_compose`.