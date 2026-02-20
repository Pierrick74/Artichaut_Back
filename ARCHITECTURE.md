# Architecture Hexagonale — Artichaut Back

Guide pour les nouveaux développeurs : comprendre où développer et quelles annotations utiliser.

---

## Schéma d'architecture

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                            CLIENT (Vue.js)                                  │
└──────────────────────────────────┬──────────────────────────────────────────┘
                                   │ HTTP (JSON)
                                   ▼
┌─────────────────────────────────────────────────────────────────────────────┐
│  ADAPTER IN — Web  (adapter/in/web/)                                        │
│                                                                             │
│  ┌──────────────────┐  ┌──────────────────┐  ┌────────────────────┐         │
│  │ BookingRestAdapter│  │OptionRestAdapter │  │PromocodeRestAdapter│        │
│  │ @RestController   │  │ @RestController  │  │ @RestController    │        │
│  └───────┬──────────┘  └───────┬──────────┘  └────────┬───────────┘         │
│          │                     │                      │                     │
│  ┌───────┴──────────┐  ┌──────┴───────────┐  ┌───────┴───────────┐          │
│  │ BookingRequest    │  │ OptionRequest    │  │ PromocodeRequest  │  DTOs   │
│  │ BookingResponse   │  │ OptionResponse   │  │ PromocodeResponse │         │
│  └──────────────────┘  └──────────────────┘  └───────────────────┘          │
│                                                                             │
│  ┌──────────────────────────────────────────────────────────────┐           │
│  │ GlobalExceptionHandler  @RestControllerAdvice                │           │
│  └──────────────────────────────────────────────────────────────┘           │
└──────────────────────────────────┬──────────────────────────────────────────┘
                                   │ appelle les Ports IN (interfaces)
                                   ▼
┌─────────────────────────────────────────────────────────────────────────────┐
│  DOMAIN  (domain/)                          ⚠ AUCUNE annotation Spring/JPA  │
│                                                                             │
│  ┌─ port/in/ (interfaces) ──────────────────────────────────────────┐       │
│  │  BookingCommandUseCase    OptionCommandUseCase   PromocodeCmd... │       │
│  │  BookingQueryUseCase      OptionQueryUseCase     PromocodeQry... │       │
│  │  CreateBookingCommand     CreateOptionCommand    CreatePromo...  │       │
│  └──────────────────────────────────┬───────────────────────────────┘       │
│                                     │ implémenté par                        │
│  ┌─ service/ ───────────────────────┴───────────────────────────────┐       │
│  │  BookingDomainService  OptionDomainService  PromocodeDomainSvc   │       │
│  │  (logique métier pure — pas d'annotation Spring)                 │       │
│  └──────────────────────────────────┬───────────────────────────────┘       │
│                                     │ utilise                               │
│  ┌─ port/out/ (interfaces) ─────────┴───────────────────────────────┐       │
│  │  BookingJpaRepository  OptionJpaRepository  PromocodeJpaRepo     │       │
│  └──────────────────────────────────┬───────────────────────────────┘       │
│                                     │                                       │
│  ┌─ model/ ─────────────────────────┼───────────────────────────────┐       │
│  │  Booking    Option    Promocode  │  PaymentStatus    PriceMode   │       │
│  │  (@Data @Builder — Lombok only)  │                               │       │
│  └──────────────────────────────────┼───────────────────────────────┘       │
│                                     │                                       │
│  ┌─ exception/ ─────────────────────┼───────────────────────────────┐       │
│  │  BookingNotFoundException        │  BookingAlreadyExistsException│       │
│  │  OptionNotFoundException         │  PromocodeNotFoundException   │       │
│  └──────────────────────────────────┼───────────────────────────────┘       │
└──────────────────────────────────────┬──────────────────────────────────────┘
                                       │ implémenté par les Adapters OUT
                                       ▼
┌─────────────────────────────────────────────────────────────────────────────┐
│  ADAPTER OUT — Persistence  (adapter/out/persistence/)                      │
│                                                                             │
│  ┌─ JPA Adapters (@Component) ──────────────────────────────────────┐       │
│  │  BookingJpaAdapter   OptionJpaAdapter   PromocodeJpaAdapter      │       │
│  │  (mapping Entity ↔ Domain Model)                                 │       │
│  └──────────────────────────────────┬───────────────────────────────┘       │
│                                     │ utilise                               │
│  ┌─ Spring Data Repositories ───────┴───────────────────────────────┐       │
│  │  BookingSpringDataRepository  extends JpaRepository              │       │
│  │  OptionSpringDataRepository   extends JpaRepository              │       │
│  │  PromocodeSpringDataRepository extends JpaRepository             │       │
│  └──────────────────────────────────┬───────────────────────────────┘       │
│                                     │ persiste                              │
│  ┌─ JPA Entities (@Entity) ─────────┴───────────────────────────────┐       │
│  │  BookingJpaEntity   OptionJpaEntity   PromocodeJpaEntity         │       │
│  └──────────────────────────────────────────────────────────────────┘       │
└──────────────────────────────────┬──────────────────────────────────────────┘
                                   │
                                   ▼
┌─────────────────────────────────────────────────────────────────────────────┐
│  INFRASTRUCTURE  (infrastructure/config/)                                    │
│                                                                             │
│  BeanConfiguration  @Configuration @Bean  (câblage des services domaine)    │
│  SecurityConfiguration  @Configuration    (CORS, CSRF, auth)                │
└─────────────────────────────────────────────────────────────────────────────┘
                                   │
                                   ▼
                          ┌─────────────────┐
                          │   MySQL (JPA)    │
                          └─────────────────┘
```

---

## Flux d'une requête HTTP

```
1. Le client envoie une requête HTTP
                │
2. Le Controller (@RestController) reçoit la requête
   → Désérialise le JSON en DTO (Request)
                │
3. Le Controller appelle le Port IN (interface UseCase)
                │
4. Le Domain Service exécute la logique métier
   → Manipule les modèles du domaine
   → Appelle le Port OUT (interface Repository) si besoin
                │
5. Le JPA Adapter (@Component) implémente le Port OUT
   → Convertit Domain Model → JPA Entity
   → Appelle le Spring Data Repository
   → Convertit JPA Entity → Domain Model
                │
6. Le Controller convertit le Domain Model en DTO (Response)
   → Retourne la réponse HTTP au client
```

---

## Où développer ? Guide par couche

### 1. Domain — `domain/`

> Le coeur de l'application. C'est ici que vit la logique métier.

| Sous-dossier | Quoi y mettre | Annotations autorisées |
|---|---|---|
| `domain/model/` | Entités métier (POJO) et enums | `@Data` `@Builder` `@NoArgsConstructor` `@AllArgsConstructor` (Lombok uniquement) |
| `domain/port/in/` | Interfaces des use cases + objets Command | `@Data` (Lombok uniquement sur les Commands) |
| `domain/port/out/` | Interfaces des repositories (contrats) | **Aucune** |
| `domain/service/` | Implémentation de la logique métier | **Aucune** (les beans sont déclarés dans `BeanConfiguration`) |
| `domain/exception/` | Exceptions métier (`extends RuntimeException`) | **Aucune** |

**Interdit dans le domaine** : `@Entity`, `@Component`, `@Service`, `@Repository`, `@RestController`, `@Autowired`, tout import `jakarta.*` ou `org.springframework.*`.

---

### 2. Adapter IN (Web) — `adapter/in/web/`

> Point d'entrée HTTP. Reçoit les requêtes, délègue au domaine, retourne les réponses.

| Type de classe | Convention de nommage | Annotations à utiliser |
|---|---|---|
| Controller | `*RestAdapter` | `@RestController` `@RequestMapping("/api/...")` `@RequiredArgsConstructor` |
| DTO Requête | `*Request` | `@Data` `@NoArgsConstructor` `@AllArgsConstructor` |
| DTO Réponse | `*Response` | `@Data` `@NoArgsConstructor` `@AllArgsConstructor` |
| Gestion d'erreurs | `GlobalExceptionHandler` | `@RestControllerAdvice` `@ExceptionHandler(...)` |

**Annotations sur les méthodes des Controllers :**

| Annotation | Utilisation |
|---|---|
| `@GetMapping` | Lecture d'une ressource |
| `@PostMapping` | Création d'une ressource |
| `@PutMapping` | Mise à jour complète |
| `@PatchMapping` | Mise à jour partielle |
| `@DeleteMapping` | Suppression |
| `@PathVariable` | Paramètre dans l'URL (`/api/bookings/{id}`) |
| `@RequestParam` | Paramètre de requête (`?name=value`) |
| `@RequestBody` | Corps JSON de la requête |

---

### 3. Adapter OUT (Persistence) — `adapter/out/persistence/`

> Accès à la base de données. Convertit entre modèles du domaine et entités JPA.

| Type de classe | Convention de nommage | Annotations à utiliser |
|---|---|---|
| Entité JPA | `*JpaEntity` | `@Entity` `@Table(name="...")` `@Data` `@Builder` `@NoArgsConstructor` `@AllArgsConstructor` |
| Adapter de persistence | `*JpaAdapter` | `@Component` `@RequiredArgsConstructor` |
| Interface domaine du repo | `*JpaRepository` | **Aucune** (interface pure dans `adapter/out/persistence/repository/`) |
| Interface Spring Data | `*SpringDataRepository` | Hérite de `JpaRepository<Entity, Integer>` |

**Annotations JPA sur les champs des entités :**

| Annotation | Utilisation |
|---|---|
| `@Id` | Clé primaire |
| `@GeneratedValue(strategy = GenerationType.IDENTITY)` | Auto-incrément |
| `@Column(nullable = false)` | Colonne obligatoire |
| `@Column(unique = true)` | Valeur unique |
| `@Enumerated(EnumType.STRING)` | Enum stocké en texte |
| `@ManyToOne` | Relation N-1 |
| `@JoinColumn(name = "...")` | Colonne de jointure |
| `@Transactional` | Sur les méthodes de suppression custom |

---

### 4. Infrastructure — `infrastructure/config/`

> Configuration Spring : câblage des beans et sécurité.

| Type de classe | Annotations à utiliser |
|---|---|
| Configuration des beans domaine | `@Configuration` + `@Bean` sur chaque méthode factory |
| Configuration sécurité | `@Configuration` + `@Bean` pour `SecurityFilterChain` |

**Pourquoi `@Bean` dans `BeanConfiguration` ?**
Les services du domaine n'ont pas d'annotations Spring. On les instancie manuellement via `@Bean` pour respecter l'isolation du domaine.

```java
@Configuration
public class BeanConfiguration {
    @Bean
    public BookingDomainService bookingDomainService(
            BookingJpaRepository bookingJpaRepository,
            PromocodeDomainService promocodeDomainService) {
        return new BookingDomainService(bookingJpaRepository, promocodeDomainService);
    }
}
```

---

## Checklist : ajouter une nouvelle fonctionnalité

Exemple : ajouter la gestion des **Chambres (Room)**.

```
1. domain/model/Room.java
   → @Data @Builder — le modèle métier

2. domain/port/in/RoomCommandUseCase.java
   → Interface : create(), update(), delete()

3. domain/port/in/RoomQueryUseCase.java
   → Interface : getById(), getAll()

4. domain/port/in/CreateRoomCommand.java
   → @Data — objet de commande

5. domain/port/out/ → (l'interface repository est dans adapter/out/persistence/repository/)
   adapter/out/persistence/repository/RoomJpaRepository.java
   → Interface : save(), findById(), findAll(), deleteById()

6. domain/service/RoomDomainService.java
   → Implémente RoomCommandUseCase + RoomQueryUseCase
   → Aucune annotation Spring

7. domain/exception/RoomNotFoundException.java
   → extends RuntimeException

8. adapter/out/persistence/entity/RoomJpaEntity.java
   → @Entity @Table(name="room")

9. adapter/out/persistence/repository/RoomSpringDataRepository.java
   → extends JpaRepository<RoomJpaEntity, Integer>

10. adapter/out/persistence/RoomJpaAdapter.java
    → @Component — implémente RoomJpaRepository
    → Mapping Entity ↔ Domain Model

11. adapter/in/web/RoomRequest.java + RoomResponse.java
    → @Data — DTOs

12. adapter/in/web/RoomRestAdapter.java
    → @RestController @RequestMapping("/api/rooms")

13. infrastructure/config/BeanConfiguration.java
    → Ajouter @Bean roomDomainService(...)

14. adapter/in/web/GlobalExceptionHandler.java
    → Ajouter @ExceptionHandler(RoomNotFoundException.class)
```

---

## Résumé des annotations par couche

```
┌─────────────────┬──────────────────────────────────────────────────┐
│     COUCHE       │              ANNOTATIONS                        │
├─────────────────┼──────────────────────────────────────────────────┤
│                 │  @Data  @Builder                                 │
│  DOMAIN         │  @NoArgsConstructor  @AllArgsConstructor         │
│  (model,service)│  (Lombok uniquement — AUCUN Spring/JPA)          │
├─────────────────┼──────────────────────────────────────────────────┤
│  ADAPTER IN     │  @RestController  @RequestMapping                │
│  (web)          │  @GetMapping @PostMapping @PutMapping            │
│                 │  @PatchMapping @DeleteMapping                    │
│                 │  @PathVariable @RequestParam @RequestBody        │
│                 │  @RestControllerAdvice @ExceptionHandler         │
│                 │  @RequiredArgsConstructor                        │
│                 │  @Data (DTOs)                                    │
├─────────────────┼──────────────────────────────────────────────────┤
│  ADAPTER OUT    │  @Entity @Table @Id @GeneratedValue              │
│  (persistence)  │  @Column @Enumerated @ManyToOne @JoinColumn      │
│                 │  @Component @Transactional                       │
│                 │  @RequiredArgsConstructor                        │
│                 │  @Data @Builder (Entities)                       │
│                 │  JpaRepository<E, ID> (Spring Data)              │
├─────────────────┼──────────────────────────────────────────────────┤
│  INFRASTRUCTURE │  @Configuration  @Bean                           │
│  (config)       │  @SpringBootApplication                          │
└─────────────────┴──────────────────────────────────────────────────┘
```

---

## Rappel : la règle de dépendance

```
        Adapter IN (web)
              │
              ▼
    ┌───── DOMAIN ─────┐
    │  (ne dépend de   │
    │   rien d'autre)  │
    └──────────────────┘
              ▲
              │
        Adapter OUT (persistence)
```

**Les dépendances pointent toujours vers le domaine.** Le domaine ne connait ni Spring, ni JPA, ni les controllers, ni les entités de la base.