# Audit — RoomRestAdapter.java

## Problèmes identifiés

| # | Sévérité | Description |
|---|----------|-------------|
| 1 | **Moyenne** | Pas de validation des entrées (`@Valid` manquant) |
| 2 | **Faible** | `CreateRoomCommand` utilisé pour create ET update |
| 3 | **Moyenne** | `toResponse()` : NPE possible si `roomType == null` |
| 4 | **Faible** | `priceRoom` en `int` dans `RoomResponse` |
| 5 | **Faible** | `RoomAlreadyExistsException` mappée en 400 au lieu de 409 |

---

## Détail

### 1. Validation manquante (`RoomRestAdapter.java` l. 27, 39)

`@Valid` est absent sur les `@RequestBody`. Une requête avec `roomNumber = 0` ou `idType = -1` traverse sans erreur. `RoomRequest` n'a également aucune contrainte Bean Validation.

```java
// à corriger
public ResponseEntity<RoomResponse> create(@RequestBody @Valid RoomRequest request)
```

Ajouter `@Valid` sur chaque `@RequestBody` et des contraintes dans `RoomRequest` (`@Positive`, `@Min(1)`, etc.).

---

### 2. `CreateRoomCommand` réutilisée pour `update` (l. 40–44)

Les deux opérations partagent la même commande. Si la mise à jour devient partielle ou porte des règles différentes, le couplage posera problème.

**Recommandation :** créer un `UpdateRoomCommand` dédié.

---

### 3. NPE potentielle dans `toResponse()` (l. 97–101)

```java
room.getRoomType().getIdType()  // crash si roomType == null
```

Aucun guard ni Optional. Si le chargement JPA de `roomType` échoue ou est lazy non initialisé hors transaction, le controller lève un 500 non explicite.

**Recommandation :** ajouter un guard ou s'assurer que le service garantit un `roomType` non null à la sortie.

---

### 4. `priceRoom` en `int` (`RoomResponse.java` l. 16)

Un prix stocké en `int` ne peut pas représenter de décimales. Si l'unité est des centimes c'est acceptable, mais ce n'est pas documenté. `BigDecimal` est la convention standard pour les montants.

**Recommandation :** utiliser `BigDecimal` ou documenter explicitement l'unité (ex. centimes).

---

### 5. `RoomAlreadyExistsException` mappée en 400 (`GlobalExceptionHandler.java` l. 34)

Un conflit de ressource existante devrait retourner **409 Conflict**, pas 400. `BookingAlreadyExistsException` est correctement en 409 — `RoomAlreadyExistsException` devrait l'être aussi pour être cohérent.

```java
// à corriger dans GlobalExceptionHandler.java
return ResponseEntity.status(HttpStatus.CONFLICT) // au lieu de BAD_REQUEST
```

---

## Ce qui est bien fait

- Architecture hexagonale respectée : zéro logique métier dans le controller, tout délégué aux use cases.
- Autorisation via `@PreAuthorize` sur toutes les mutations (create, update, delete) — les GET sont publics.
- `GlobalExceptionHandler` couvre `RoomNotFoundException` et `RoomAlreadyExistsException`.
- Lombok bien utilisé, pas de boilerplate inutile.