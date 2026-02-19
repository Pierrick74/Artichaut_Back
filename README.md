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