# Back — code

Ordre de lecture du code, requête par requête. Concepts : [concepts.md](concepts.md).
Chemins relatifs à `annuaire-api/src/main/java/nc/annuaire/`. IntelliJ : `Ctrl+Shift+N` ouvre un fichier, `Ctrl+F12` liste ses méthodes, `Ctrl+B` saute à une définition.

## 1. Fondations : migrations et entités

| Ordre | Fichier | À comprendre |
|---|---|---|
| 1 | `resources/db/migration/V1` à `V7` | Création des tables (V1, V4), données (V2, V3, V5), évolution du téléphone (V6 `ALTER ... USING`, V7) |
| 2 | `resources/application.yml` | `ddl-auto: validate` : Hibernate vérifie, Flyway crée. `open-in-view: false` |
| 3 | `entity/BaseEntity.java` | 4 champs d'audit, `@MappedSuperclass`, `updatable = false`, `markAsModified` |
| 4 | `config/JpaAuditingConfig.java` | Active l'audit, auteur `"system"` |
| 5 | `entity/City.java`, `entity/Profession.java` | Entité simple : `@Id`, `@Column`, `@Enumerated(STRING)` |
| 6 | `entity/Professional.java` | Relations : `@ManyToOne` (métier), `@ManyToMany` + `@JoinTable` (communes) |
| 7 | `enums/Province.java`, `enums/ProfessionalStatus.java` | Valeurs stockées en texte |

## 2. Recherche : `GET /api/professionals?province=SUD`

```mermaid
sequenceDiagram
  participant F as Front
  participant C as ProfessionalController
  participant S as ProfessionalService
  participant Sp as ProfessionalSpecifications
  participant R as ProfessionalRepository
  participant M as ProfessionalMapper
  F->>C: GET /api/professionals?province=SUD
  C->>S: search(null, null, SUD)
  S->>Sp: search(...)
  Sp-->>S: filtres (ACTIVE + province + distinct)
  S->>R: findAll(specification, tri)
  R-->>S: entités (1 requête SQL)
  S->>M: toSummaryDto
  S-->>C: DTO
  C-->>F: 200 JSON
```

| Ordre | Fichier | Méthode | Ce qu'elle fait |
|---|---|---|---|
| 1 | `controller/ProfessionalController.java` | `search` | Lit les 3 filtres facultatifs (`@RequestParam`) |
| 2 | `service/ProfessionalService.java` | `search` | Transaction lecture seule, tri par nom, conversion en DTO |
| 3 | `repository/ProfessionalSpecifications.java` | `search` | Ajoute un filtre seulement s'il est fourni, fiches `ACTIVE`, `distinct` |
| 4 | `repository/ProfessionalRepository.java` | `findAll` | `@EntityGraph` : métier et communes dans la même requête (évite N+1) |
| 5 | `mapper/ProfessionalMapper.java` | `toSummaryDto`, `toSortedCities` | Entité → ligne de résultat, communes triées à la française |
| 6 | `dto/ProfessionalSummaryDto.java` | — | Forme du JSON : seulement ce que la liste affiche |

Référentiels (`GET /api/professions`, `GET /api/cities`) : même chaîne sans filtre, via `ReferenceController`, `ReferenceService`, `ReferenceMapper`.

## 3. Création : `POST /api/professionals`

```mermaid
sequenceDiagram
  participant F as Front
  participant C as ProfessionalController
  participant S as ProfessionalService
  participant R as Repositories
  participant M as ProfessionalMapper
  F->>C: POST (JSON)
  Note over C: @Valid : règle violée → 400
  C->>S: create(request)
  S->>S: normalize
  S->>R: existsByEmail → 409 si pris
  S->>R: findById, findAllById → 400 si inconnu
  S->>M: updateEntity
  S->>R: saveAndFlush (INSERT + audit)
  S->>M: toDetailDto
  C-->>F: 201 + Location
```

| Ordre | Fichier | Méthode | Ce qu'elle fait |
|---|---|---|---|
| 1 | `controller/ProfessionalController.java` | `create` | `@Valid @RequestBody`, réponse 201 + en-tête `Location` |
| 2 | `dto/ProfessionalRequest.java` | — | Règles de validation, messages en français, tailles = colonnes (RI-15) |
| 3 | `service/ProfessionalService.java` | `create` | Orchestration dans une transaction |
| 4 | idem | `normalize` | Retire les espaces, adresse vide → `null` |
| 5 | `repository/ProfessionalRepository.java` | `existsByEmail` | Méthode dérivée : Spring écrit le SQL depuis le nom |
| 6 | `service/ProfessionalService.java` | `resolveProfession`, `resolveCities` | Identifiants → entités, 400 si inconnus |
| 7 | `mapper/ProfessionalMapper.java` | `updateEntity` | DTO → entité par les setters ; `markAsModified` si les communes changent |
| 8 | `service/ProfessionalService.java` | `saveAndFlush` (appel) | `INSERT` immédiat : audit et `id` remplis avant le DTO |
| 9 | `mapper/ProfessionalMapper.java` | `toDetailDto` | Entité → fiche détaillée |

## 4. Modification et fiche : `PUT /{id}`, `GET /{id}`

| Endpoint | Service | Différence avec la création |
|---|---|---|
| `GET /{id}` | `findById` → `getWithRelations` | Lecture seule, `findWithRelationsById` (`@EntityGraph`), 404 si inconnue |
| `PUT /{id}` | `update` | Charge la fiche existante, vérifie l'email avec `existsByEmailAndIdNot`, même `updateEntity` |

## 5. Erreurs

`exception/GlobalExceptionHandler.java` (`@RestControllerAdvice`) : toute exception devient un `ProblemDetail`.

| Cas | Exception | Méthode | Code |
|---|---|---|---|
| Champ invalide | `MethodArgumentNotValidException` | `handleMethodArgumentNotValid` | 400 |
| Paramètre d'URL invalide (`province=OUEST`) | `TypeMismatchException` | `handleTypeMismatch` | 400 |
| JSON absent ou mal formé | `HttpMessageNotReadableException` | `handleHttpMessageNotReadable` | 400 |
| Métier ou commune inconnus | `InvalidReferenceException` | `handleInvalidReference` | 400 |
| Fiche inconnue | `ResourceNotFoundException` | `handleNotFound` | 404 |
| Email déjà pris | `DuplicateEmailException` | `handleDuplicateEmail` | 409 |
| Contrainte de base violée (filet) | `DataIntegrityViolationException` | `handleDataIntegrity` | 409 |

Les 400 de validation ajoutent `errors` : un message par champ, pour le formulaire du front.

Requêtes d'essai : `annuaire-api/http/search.http`, `annuaire-api/http/write.http`.
