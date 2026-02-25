# Architecture Hexagonale — Artichaut Back

## Structure des fichiers

```
src/main/java/com/hotelArtichaut/back/
│
├── domain/                        # Coeur métier — AUCUN import Spring/JPA
│   ├── model/                     # Entités métier (POJO Lombok)
│   ├── port/in/                   # Interfaces use cases + objets Command
│   ├── service/                   # Implémentation logique métier
│   └── exception/                 # Exceptions métier
│
├── adapter/
│   ├── in/web/                    # Adapter entrant (HTTP)
│   │   ├── *RestAdapter.java      # Controllers (@RestController)
│   │   ├── *Request.java          # DTOs entrants
│   │   └── *Response.java         # DTOs sortants
│   │
│   └── out/persistence/           # Adapter sortant (BDD)
│       ├── *JpaAdapter.java       # Implémente le port, fait le mapping (@Component)
│       ├── entity/*JpaEntity.java # Entités JPA (@Entity)
│       └── repository/
│           ├── *JpaRepository.java          # Interface port (contrat domaine)
│           └── *SpringDataRepository.java   # Interface Spring Data (extends JpaRepository<E,ID>)
│
└── infrastructure/config/         # Configuration Spring (@Configuration, @Bean)
```

---

## Points clés

### 1. Lombok — Getters, setters et constructeurs automatiques

Lombok génère le code boilerplate à la compilation. Pas besoin d'écrire les getters/setters/constructeurs manuellement.

| Annotation | Ce qu'elle génère |
|---|---|
| `@Data` | Getters + setters + `equals()` + `hashCode()` + `toString()` |
| `@Builder` | Pattern builder : `Booking.builder().idClient(1).build()` |
| `@NoArgsConstructor` | Constructeur sans arguments : `new Booking()` |
| `@AllArgsConstructor` | Constructeur avec tous les champs : `new Booking(id, idClient, ...)` |
| `@RequiredArgsConstructor` | Constructeur avec les champs `final` (utilisé pour l'injection de dépendances) |

Exemple concret — ce code :
```java
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Option {
    private int id;
    private int priceOption;
    private String nameOption;
}
```
Génère automatiquement : `getId()`, `setId()`, `getPriceOption()`, `setPriceOption()`, `getNameOption()`, `setNameOption()`, `equals()`, `hashCode()`, `toString()`, `Option.builder()`, `new Option()`, `new Option(id, priceOption, nameOption)`.

Pour l'injection de dépendances, `@RequiredArgsConstructor` évite d'écrire le constructeur :
```java
@Component
@RequiredArgsConstructor
public class BookingJpaAdapter {
    private final BookingSpringDataRepository bookingSpringDataRepository; // injecté automatiquement
}
```

---

### 2. Relations JPA — `@ManyToOne` sauvegarde uniquement l'id

Quand une entité JPA a une relation `@ManyToOne`, on passe l'**objet entité complet** en Java, mais Hibernate stocke **uniquement la FK (l'id)** en base.

```java
// Dans OptionBookingJpaEntity :
@ManyToOne
@JoinColumn(name = "id_booking", nullable = false)
private BookingJpaEntity booking;    // objet complet en Java

@ManyToOne
@JoinColumn(name = "id_option", nullable = false)
private OptionJpaEntity option;      // objet complet en Java
```

A la sauvegarde, Hibernate génère :
```sql
INSERT INTO option_booking (id_booking, id_option, option_quantity) VALUES (3, 7, 2)
-- Hibernate extrait automatiquement booking.getId() → 3 et option.getId() → 7
```

C'est pour ça que dans le JpaAdapter, on charge les entités référencées avant de sauvegarder :
```java
// Dans OptionBookingJpaAdapter.toEntity() :
BookingJpaEntity bookingEntity = bookingSpringDataRepository.findById(optionBooking.getIdBooking())
        .orElseThrow(() -> new RuntimeException("Booking not found"));
OptionJpaEntity optionEntity = optionSpringDataRepository.findById(optionBooking.getIdOption())
        .orElseThrow(() -> new RuntimeException("Option not found"));

return new OptionBookingJpaEntity(id, bookingEntity, optionEntity, quantity);
```

Le modèle domaine reste simple avec des `int` (pas de dépendance JPA) :
```java
// Dans domain/model/OptionBooking :
private int idBooking;   // juste l'id
private int idOption;    // juste l'id
```

---

### 3. Règle de dépendance

```
  Adapter IN (web)  →  DOMAIN  ←  Adapter OUT (persistence)
```

Les dépendances pointent toujours **vers le domaine**. Le domaine ne connait ni Spring, ni JPA, ni les controllers.

---

### 4. Flux d'une requête

```
Client HTTP
  → Controller (désérialise JSON → DTO Request)
    → Port IN (interface UseCase)
      → Domain Service (logique métier)
        → Port OUT (interface Repository)
          → JPA Adapter (Domain Model ↔ JPA Entity)
            → Spring Data Repository
              → MySQL
```

---

## Checklist : ajouter une nouvelle entité

Exemple : ajouter **Room**.

1. `domain/model/Room.java` — POJO Lombok
2. `domain/port/in/RoomCommandUseCase.java` — interface (create, update, delete)
3. `domain/port/in/RoomQueryUseCase.java` — interface (getById, getAll)
4. `domain/service/RoomDomainService.java` — logique métier, aucune annotation Spring
5. `domain/exception/RoomNotFoundException.java` — extends RuntimeException
6. `adapter/out/persistence/repository/RoomJpaRepository.java` — interface port (save, findById, deleteById...)
7. `adapter/out/persistence/repository/RoomSpringDataRepository.java` — extends JpaRepository
8. `adapter/out/persistence/entity/RoomJpaEntity.java` — @Entity @Table
9. `adapter/out/persistence/RoomJpaAdapter.java` — @Component, mapping toEntity/toDomain
10. `adapter/in/web/RoomRequest.java` + `RoomResponse.java` — DTOs
11. `adapter/in/web/RoomRestAdapter.java` — @RestController
12. `infrastructure/config/BeanConfiguration.java` — ajouter @Bean
13. `adapter/in/web/GlobalExceptionHandler.java` — ajouter @ExceptionHandler