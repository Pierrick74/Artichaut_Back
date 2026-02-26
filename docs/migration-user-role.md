# Migration — Colonne user_role

## Problème

L'erreur suivante peut apparaître au démarrage si la colonne `user_role` en base a été créée avec une taille insuffisante :

```
Data truncated for column 'user_role' at row 1
```

**Cause** : la valeur `SUPER_ADMIN` fait 11 caractères. Si la colonne a été créée avant l'ajout de ce rôle, sa taille peut être trop petite.

---

## Correction manuelle (base existante)

Si la base de données existe déjà, `ddl-auto=update` ne modifie pas les colonnes existantes. Il faut donc modifier la colonne manuellement.

### 1. Entrer dans le conteneur MySQL

```bash
docker exec -it artichaut-db-dev mysql -u artichaut_user -partichaut_password artichaut
```

### 2. Modifier la colonne

```sql
ALTER TABLE `user` MODIFY user_role VARCHAR(50) NOT NULL;
```

### 3. Vérifier

```sql
DESCRIBE `user`;
```

La colonne `user_role` doit afficher `varchar(50)`.

### 4. Quitter

```sql
exit
```

---

## Nouvelle base (création from scratch)

Aucune action nécessaire. L'entité JPA `UserJpaEntity` définit désormais `length = 50` sur la colonne :

```java
@Enumerated(EnumType.STRING)
@Column(nullable = false, length = 50)
private UserRole UserRole;
```

Hibernate crée directement la colonne en `VARCHAR(50)` au premier démarrage.

---

## Rôles disponibles et taille

| Rôle          | Longueur |
|---------------|----------|
| CLIENT        | 6        |
| EMPLOYEE      | 8        |
| ADMIN         | 5        |
| SUPER_ADMIN   | 11       |

