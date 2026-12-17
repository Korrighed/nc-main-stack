# Back — concepts

Notions de Java, Spring et JPA utilisées dans le projet, avec l'équivalent Laravel.
Où elles apparaissent dans le code : [code.md](code.md).

## Sommaire

1. [Java vu depuis PHP](#1-java-vu-depuis-php)
2. [Les couches](#2-les-couches)
3. [Build et démarrage](#3-build-et-démarrage)
4. [Base de données et migrations](#4-base-de-données-et-migrations)
5. [Entités et ORM](#5-entités-et-orm)
6. [Accès aux données](#6-accès-aux-données)
7. [Requête, réponse, erreurs](#7-requête-réponse-erreurs)
8. [Injection et transactions](#8-injection-et-transactions)

## 1. Java vu depuis PHP

- **Compilé et typé statiquement.** Le code devient du bytecode avant exécution. Une erreur de type bloque la compilation ; en PHP elle apparaît à l'exécution.
- **Le serveur tourne en continu.** Pas de cycle « une requête = un script ». L'application démarre une fois et garde son état en mémoire.
- **Injection de dépendances partout.** Spring crée les objets (*beans*) et les injecte par le constructeur. Même principe que le Service Container de Laravel, mais systématique.
- **Annotations.** Les `@Quelquechose` sont des métadonnées lues par Spring et Hibernate. Équivalent : les attributs PHP 8 `#[Route(...)]`.
- **Data Mapper, pas Active Record.** Eloquent : `$user->save()`. JPA : l'entité est passive, le repository sauvegarde (`repository.save(user)`).

## 2. Les couches

Chaque couche ne connaît que sa voisine. Le controller ne voit jamais d'entité ; le repository ne voit jamais de DTO.

```mermaid
flowchart LR
  F[Front] <-->|JSON| C[Controller]
  C <-->|DTO| S[Service]
  S <-->|Entité| R[Repository]
  R <-->|SQL via Hibernate| DB[(PostgreSQL)]
  S -.->|appelle| M[Mapper : Entité ↔ DTO]
```

| Couche | Rôle | Laravel |
|---|---|---|
| Controller | Reçoit la requête HTTP, renvoie un DTO | Controller + `routes/api.php` |
| DTO | Forme du JSON échangé avec le front | API Resource (sortie), Form Request (entrée) |
| Service | Logique métier, transaction | Classe de service / Action |
| Mapper | Convertit entité ↔ DTO | `toArray()` d'une Resource |
| Repository | Lit et écrit les entités | Méthodes Eloquent (`Model::where()`) |
| Entité | Une classe = une table, un champ = une colonne | Modèle Eloquent |

## 3. Build et démarrage

| Terme | Définition | Laravel |
|---|---|---|
| JVM | Programme qui exécute le bytecode. Un processus permanent | — (PHP repart de zéro à chaque requête) |
| Bytecode | Fichiers `.class` produits par `javac` à partir des `.java` | — |
| Maven | Build : dépendances, compilation, tests, `.jar` | Composer + autoload |
| `pom.xml` | Dépendances, version de Java, plugins | `composer.json` |
| Maven Wrapper (`mvnw`) | Télécharge la bonne version de Maven, aucune installation globale | — |
| Starter | Dépendance qui en regroupe plusieurs (`spring-boot-starter-data-jpa` = Hibernate + JPA + Spring Data) | Paquet méta |
| Lombok | Branché dans le compilateur : `@Getter`, `@Setter`, `@RequiredArgsConstructor` ajoutent les méthodes dans le `.class`, pas dans le source | — |
| DevTools | Redémarre l'application (≈ 0,3 s) quand `target/classes` change. Désactivé en production | — |
| Volume nommé / bind mount | Volume : données PostgreSQL conservées. Bind mount (`./:/app`) : le conteneur lit le code du disque | Sail |

Démarrage de l'application :

```mermaid
flowchart TD
  A["./mvnw compile"] --> B["javac : .java → .class<br/>Lombok ajoute getters et setters"]
  B --> C["DevTools voit target/classes changer → redémarre"]
  C --> D["Flyway : joue les migrations pas encore appliquées"]
  D --> E["Hibernate : compare chaque @Entity à sa table (validate)"]
  E -->|écart| X["Arrêt : Schema-validation error"]
  E -->|OK| F["Spring crée les beans"]
  F --> G["Tomcat écoute sur 8080 : Started ..."]
```

## 4. Base de données et migrations

| Terme | Définition | Laravel |
|---|---|---|
| Flyway | Applique les `V<n>__description.sql` dans l'ordre **au démarrage**, note chaque version dans `flyway_schema_history` | `php artisan migrate`, table `migrations` |
| Checksum | Empreinte de chaque migration appliquée. Modifier un fichier déjà joué bloque le démarrage : toute évolution = nouvelle version | — (Laravel ne vérifie pas) |
| DDL transactionnel | Sous PostgreSQL, `CREATE` et `ALTER` s'annulent par `ROLLBACK` : on teste une migration sans trace | Impossible sous MySQL |
| Collation | Règle de comparaison du texte. `fr_ci_ai` : insensible à la casse et aux accents (`'medecin' = 'Médecin'`) | — |
| Clé étrangère | Colonne qui pointe vers l'`id` d'une autre table ; la base refuse une valeur inexistante | `foreignId()->constrained()` |
| Table de liaison | Paires d'identifiants, pour une relation plusieurs-à-plusieurs | Table pivot |
| `CHECK` | Règle vérifiée par la base à chaque écriture, ex. `CHECK (phone ~ '^\+[1-9][0-9]{6,14}$')` | — |
| E.164 | Format international d'un numéro : `+687271104`, sans espace | — |

## 5. Entités et ORM

| Terme | Définition | Laravel |
|---|---|---|
| ORM | Traduit objets ↔ lignes SQL | Eloquent |
| JPA (Jakarta Persistence) | La norme : annotations `@Entity`, `@Column`... (`jakarta.persistence.*`) | — |
| Hibernate | L'implémentation de JPA, qui exécute le SQL | Eloquent |
| `@Entity` | Classe liée à une table. Hibernate remplit les champs par réflexion, pas par les setters | Modèle |
| `ddl-auto: validate` | Hibernate vérifie entités ↔ tables sans jamais modifier le schéma. Flyway en est seul propriétaire | — |
| `@MappedSuperclass` | Classe parente sans table ; ses champs sont recopiés dans chaque table fille | Trait |
| Audit (`@CreatedDate`, `@LastModifiedDate`, `@CreatedBy`, `@LastModifiedBy`) | Spring Data remplit ces champs avant chaque insertion ou mise à jour (`@EnableJpaAuditing`) | `timestamps()` (dates seules) |
| `@Enumerated(EnumType.STRING)` | Stocke le nom de la constante (`'SUD'`), pas sa position : ajouter une valeur ne décale rien | Cast enum |

Relations :

| Annotation | Lecture | Laravel |
|---|---|---|
| `@ManyToOne` + `@JoinColumn` | Plusieurs lignes pour une cible ; la clé étrangère est de ce côté | `belongsTo` |
| `@ManyToMany` + `@JoinTable` | Plusieurs ↔ plusieurs, via une table de liaison | `belongsToMany` |

**LAZY / EAGER** — LAZY : la relation n'est lue qu'au premier accès. EAGER : lue tout de suite. Une relation LAZY lue hors transaction lève `LazyInitializationException`.

## 6. Accès aux données

| Terme | Définition | Laravel |
|---|---|---|
| Repository | Interface sans code ; Spring génère `findAll`, `findById`, `save`, `delete`... Ne manipule que des entités | Méthodes statiques du modèle |
| Méthode dérivée | Requête déduite du nom : `existsByEmail(String email)` | `where('email', $e)->exists()` |
| Specification | Requête construite en Java (API Criteria), un filtre ajouté seulement s'il est fourni | `->when($x, fn($q) => ...)` |
| `@EntityGraph` | Charge les relations dans la même requête SQL | `->with()` |
| `DISTINCT` | Une ligne par entité malgré les jointures | `->distinct()` |

Problème N+1 :

```mermaid
flowchart LR
  subgraph SANS["Sans @EntityGraph : 41 requêtes"]
    A1[1 requête : 20 fiches] --> A2[20 requêtes : le métier de chaque fiche]
    A2 --> A3[20 requêtes : les communes de chaque fiche]
  end
  subgraph AVEC["Avec @EntityGraph : 1 requête"]
    B1[fiches JOIN métier JOIN communes]
  end
```

## 7. Requête, réponse, erreurs

| Terme | Définition | Laravel |
|---|---|---|
| `@RestController` | Associe des URL à des méthodes (`@GetMapping`, `@PostMapping`...) | Controller + routes |
| DTO | Objet de transport, sans logique ni lien avec la base. N'envoie que le nécessaire | API Resource |
| Record | Classe immuable en une ligne : `record CityDto(Long id, String name) {}` | — |
| Mapper | Seul endroit qui connaît entité et DTO | `toArray()` |
| Jackson | Bibliothèque JSON : objet Java ↔ JSON | `json_encode` |
| `@Valid @RequestBody` | Lit le JSON, remplit le record, vérifie ses annotations (`@NotBlank`, `@Size`...). Échec = 400 sans entrer dans la méthode | Form Request |
| ProblemDetail (RFC 9457) | Format normalisé des erreurs (`application/problem+json`) : `type`, `title`, `status`, `detail` | — |
| `@RestControllerAdvice` | Intercepte les exceptions de tous les controllers et les traduit en réponses HTTP | `app/Exceptions/Handler.php` |

Pourquoi pas l'entité en JSON : elle exposerait des champs internes, déclencherait des lectures LAZY hors transaction et lierait le JSON au schéma de la base.

## 8. Injection et transactions

| Terme | Définition | Laravel |
|---|---|---|
| Bean | Objet créé et géré par Spring | Service du conteneur |
| `@Component`, `@Service`, `@RestController` | Déclarent une classe comme bean | Binding dans un provider |
| Injection par constructeur | Spring fournit les dépendances. `@RequiredArgsConstructor` génère le constructeur des champs `final` | Type-hint dans le constructeur |
| `@Transactional` | Opérations SQL validées ou annulées ensemble. `readOnly = true` pour une lecture | `DB::transaction()` |
| `save` / `saveAndFlush` | `save` : écriture à la fin de la transaction. `saveAndFlush` : écriture immédiate | `save()` (toujours immédiat) |
| Entité « sale » (*dirty*) | Hibernate n'envoie un `UPDATE` que si un champ de la ligne a changé. Modifier seulement une collection n'écrit que la table de liaison | `isDirty()` |
| `open-in-view: false` | La session Hibernate se ferme à la fin du service : la conversion en DTO se fait dans le service | — |
