# Plan de réalisation

> Plan suivi pendant la formation, sorti du README le 2026-12-17. État d'avancement : `planning.md`, `profil.md`.

Objectif : apprendre la stack, pas livrer vite. Chaque étape se termine par un point de contrôle vérifiable.
Lecture recommandée : une section à la fois, dans l'ordre.

---

## 1. La stack expliquée à un développeur PHP

| Rôle | Stack de l'exercice | Équivalent PHP / Laravel |
|---|---|---|
| Langage back | Java | PHP |
| Framework back | Spring Boot | Laravel |
| Gestionnaire de dépendances + build | Maven (`pom.xml`) | Composer (`composer.json`) |
| ORM | JPA (la norme) + Hibernate (l'implémentation) | Eloquent |
| Accès aux données | Spring Data JPA (`Repository`) | Requêtes Eloquent (`Model::where(...)`) |
| Migrations BDD | Flyway ou Liquibase | `php artisan migrate` |
| Génération de code répétitif | Lombok (`@Getter`, `@Setter`) | Aucun équivalent direct (PHP a les propriétés dynamiques) |
| Objets envoyés au front | DTO | API Resources (`JsonResource`) |
| Validation des entrées | Bean Validation (`@NotBlank`, `@Email`) | Form Request (`rules()`) |
| Configuration | `application.yml` | `.env` + `config/*.php` |
| Front | Angular (TypeScript) | Blade, ou une SPA Vue/React |
| Base de données | PostgreSQL | MySQL / PostgreSQL |
| IDE | IntelliJ IDEA Ultimate | PhpStorm (même éditeur, JetBrains) |

Différences de fond PHP / Java : [`annuaire-api/docs/concepts.md`](../annuaire-api/docs/concepts.md) § 1.

---

## 2. Choix techniques à valider

| Sujet | Option A | Option B | Recommandation |
|---|---|---|---|
| Migrations | **Flyway** : fichiers SQL bruts, versionnés `V1__init.sql` | Liquibase : changelogs XML/YAML, plus abstrait | **Flyway.** SQL lisible, proche de ce que tu connais. |
| Base PostgreSQL | **Docker** (`docker compose`) | Installation Windows native | **Docker.** Déjà installé. Rien à désinstaller ensuite. |
| Structure du repo | **Mono-repo** `annuaire-api/` + `annuaire-front/` | Deux repos GitHub | **Mono-repo.** Un seul lien à donner au recruteur. |
| Format de config | **`application.yml`** | `application.properties` | **YAML.** Plus lisible pour une config imbriquée. |
| Build | **Maven Wrapper** (`mvnw`) | Maven installé globalement | **Wrapper.** Fourni par Spring Initializr, aucune installation. |

Version de Java : utiliser une version **LTS** (*Long Term Support*, support long terme). Java 25 est LTS et déjà présent sur ta machine.
Version de Spring Boot : prendre la dernière stable proposée par start.spring.io le jour de la création.

---

## 3. Installation de l'environnement

État constaté au départ (2026-12-06) : Java 25, Node 22, Angular CLI 21, Docker, Git. Finalement, Java, Maven et Node tournent dans Docker : seuls Docker et Git sont nécessaires.

À faire toi-même :

1. **IntelliJ IDEA Ultimate** — via JetBrains Toolbox. Licence payante, essai 30 jours. Licence éducation gratuite possible avec un statut étudiant (conditions à vérifier sur jetbrains.com).
2. **Plugins IntelliJ** — vérifier que Lombok est activé (inclus par défaut dans les versions récentes, à confirmer dans *Settings > Plugins*).
3. **Activer l'annotation processing** — *Settings > Build > Compiler > Annotation Processors > Enable*. Sans ça, Lombok ne génère rien et le code ne compile pas dans l'IDE.
4. **Compte GitHub** — créer un repo vide `annuaire-pro` (nom libre).

Point de contrôle :

```bash
java -version
node -v
ng version
docker --version
```

---

## 4. Architecture cible

```
deveo/
├── README.md                 # Instructions de lancement pour le recruteur
├── annuaire-api/             # Spring Boot
│   ├── README.md             # Lancement de l'API
│   ├── docs/                 # Concepts, parcours du code, modèle de données
│   ├── compose.yaml          # PostgreSQL + API (dev 100 % Docker)
│   ├── pom.xml
│   ├── mvnw
│   └── src/main/
│       ├── java/nc/annuaire/
│       │   ├── config/       # Configuration (CORS, auditing)
│       │   ├── entity/       # Entités JPA (≈ app/Models)
│       │   ├── enums/        # Enums Java
│       │   ├── repository/   # Accès BDD
│       │   ├── dto/          # Objets échangés avec le front
│       │   ├── mapper/       # Conversion Entity <-> DTO
│       │   ├── service/      # Logique métier
│       │   ├── controller/   # Endpoints REST (≈ app/Http/Controllers)
│       │   └── exception/    # Gestion centralisée des erreurs
│       └── resources/
│           ├── application.yml
│           └── db/migration/ # Scripts Flyway V1__..., V2__...
└── annuaire-front/           # Angular
    ├── README.md             # Lancement du front
    ├── docs/                 # Concepts, parcours du code
    ├── compose.yaml          # Node + ng serve
    └── src/app/
        ├── core/             # Services HTTP, modèles TypeScript
        ├── features/         # Recherche, liste, popup d'édition
        └── shared/           # Composants réutilisables
```

Flux d'une requête :

```mermaid
flowchart LR
  A[Angular] -->|HTTP JSON| B[Controller]
  B -->|DTO| C[Service]
  C -->|Entity| D[Repository]
  D -->|SQL via Hibernate| E[(PostgreSQL)]
```

Règle : le `Controller` ne voit jamais une entité. Il reçoit et renvoie des DTO.

---

## 5. Modèle de données

Modèle validé le 2026-12-06 : voir [`annuaire-api/docs/data-model.md`](../annuaire-api/docs/data-model.md).
Tables `profession`, `city` (référentiels), `professional` (fiche d'annuaire), `professional_city` (communes d'exercice, plusieurs-à-plusieurs), `app_user` (compte de connexion). Enums `Province`, `ProfessionalStatus`, `UserRole`. Champs d'audit sur toutes les tables.

---

## 6. Étapes

Chaque étape = une branche `feature/*`, mergée sur `dev`.

| # | Étape | Ce que tu apprends | Point de contrôle |
|---|---|---|---|
| 0 | Repo Git + `annuaire-api/compose.yaml` PostgreSQL | Docker, variables d'environnement, volumes | `docker compose exec db psql ...` répond depuis `annuaire-api/` |
| 1 | Générer le back via start.spring.io | Structure Maven, `pom.xml`, démarrage Spring | `./mvnw spring-boot:run` démarre sans erreur |
| 2 | Enums + `BaseEntity` + entités `Profession`, `City` + migration Flyway V1 (leurs tables) | Annotations JPA, Lombok, auditing, correspondance entité ↔ table | L'application démarre, Hibernate valide le schéma |
| 3 | Migrations Flyway V2 (communes depuis data.gouv.nc), V3 (métiers) | Versionnement du schéma et des données | Tables remplies dans PostgreSQL |
| 4 | Entité `Professional` + relations `@ManyToOne` (métier) et `@ManyToMany` (communes) + migrations V4 à V6 | Relations, clés étrangères, chargement *lazy*, évolution de schéma (`ALTER`) | Migration V6 appliquée |
| 5 | Repositories + endpoint `GET` de recherche | Spring Data, requêtes dérivées, DTO, mapper | Recherche testée avec Postman / client HTTP IntelliJ |
| 6 | Endpoints `POST` / `PUT` + validation + gestion d'erreurs | Bean Validation, `@RestControllerAdvice` | Erreur 400 propre sur un email invalide |
| 7 | Générer le front Angular | Structure Angular, composants, services | `ng serve` affiche la page |
| 8 | Page de recherche + liste | `HttpClient`, formulaires, CORS | Résultats réels affichés depuis l'API |
| 9 | Popup de modification + bouton Ajouter | Formulaires réactifs, dialogues | Création et modification persistées en BDD |
| 10 | README + nettoyage + push GitHub | Documentation de livraison | Le recruteur peut cloner et lancer en suivant le README |

Dépendances Maven prévues (chacune justifiée, exigence de la consigne) :

| Dépendance | Justification |
|---|---|
| `spring-boot-starter-web` | API REST + serveur HTTP embarqué |
| `spring-boot-starter-data-jpa` | JPA + Hibernate + repositories |
| `spring-boot-starter-validation` | Validation des DTO entrants |
| `postgresql` | Driver JDBC (pilote de connexion Java vers la BDD) |
| `flyway-core` + `flyway-database-postgresql` | Migrations versionnées |
| `lombok` | Getters, setters, constructeurs générés |
| `spring-boot-devtools` (optionnel) | Redémarrage auto en dev |

Pas de MapStruct au départ : le mapper sera écrit à la main pour comprendre ce qu'il fait.

### Répartition du travail

- **Toi** : lancer les commandes de génération, de build et de migration. Lire le code produit. Savoir l'expliquer.
- **L'agent** : écrire le code à l'intérieur des fichiers générés. Expliquer chaque ajout.

### Outils de génération

Java n'a pas d'équivalent unique à `php artisan make:*`. La génération est répartie entre plusieurs outils.

| Élément | Outil | Équivalent Laravel |
|---|---|---|
| Projet back complet + `pom.xml` | Spring Initializr (site, ou *New Project > Spring Boot* dans IntelliJ) | `composer create-project laravel/laravel` |
| Build, lancement, tests | `./mvnw clean package`, `./mvnw spring-boot:run`, `./mvnw test` | `composer install`, `php artisan serve`, `php artisan test` |
| Entités JPA, repositories | Actions IntelliJ Ultimate (*New > JPA Entity*, à vérifier selon la version) | `php artisan make:model` |
| Migrations | Fichier SQL créé à la main dans `db/migration/`, appliqué au démarrage | `php artisan make:migration` + `migrate` |
| Projet front | `ng new annuaire-front` | `npm create vite` |
| Composant, service, interface, enum | `ng generate component\|service\|interface\|enum <nom>` | `php artisan make:*` |
| Base de données | `docker compose up -d` | Sail : `./vendor/bin/sail up -d` |

Les commandes utilisées sont consignées au fur et à mesure dans `.formation/commandes.md`.

---

## 7. Glossaire

Voir [`annuaire-api/docs/concepts.md`](../annuaire-api/docs/concepts.md) et [`annuaire-front/docs/concepts.md`](../annuaire-front/docs/concepts.md).

---

## 8. Sources officielles

- Spring Initializr : https://start.spring.io
- Guide Spring « Building REST services » : https://spring.io/guides/tutorials/rest
- Spring Data JPA : https://docs.spring.io/spring-data/jpa/reference/
- Flyway : https://documentation.red-gate.com/flyway
- Lombok : https://projectlombok.org/features/
- Angular : https://angular.dev
- Inspiration UI : https://rendezvous.nc
