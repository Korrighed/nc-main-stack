# Annuaire de professionnels — Nouvelle-Calédonie

Application de recherche et de gestion de professionnels par type d'activité et par ville.
Exercice d'apprentissage proposé par un recruteur.

## Sommaire

- [Organisation du dépôt](#organisation-du-dépôt)
- [Démarche](#démarche)
- [Consigne du recruteur](#consigne-du-recruteur)
- [Plan de réalisation](#plan-de-réalisation)
- [Lancement de l'application](#lancement-de-lapplication)
- [Sources des données](#sources-des-données)

## Organisation du dépôt

| Chemin | Contenu |
|---|---|
| `README.md` | Présentation, consigne du recruteur et plan de réalisation |
| `annuaire-api/` | API Spring Boot + PostgreSQL, stack Docker autonome (`compose.yaml`) |
| `annuaire-front/` | Application Angular, stack Docker autonome *(à venir)* |
| `.claude/agents/formateur.md` | Agent Claude Code utilisé comme formateur |
| `docs/` | Documents de conception (modèle de données) |
| `.formation/` | Suivi d'apprentissage : profil, aide-mémoire des commandes, références, journal des séances |

## Démarche

Le projet sert à apprendre la stack en partant d'une expérience PHP/Laravel.
Je lance les commandes de génération, de build et de migration. Un agent IA écrit le code et l'explique, puis vérifie que je l'ai compris.
Le suivi de cette démarche est versionné dans `.formation/`.

Lancement de l'agent formateur depuis la racine du dépôt :

```bash
claude --agent formateur
```

## Consigne du recruteur

> Texte reçu du recruteur, reproduit tel quel.

L'application offre une interface simple qui permet de rechercher et afficher des professionnels en fonction de leurs type d'activité (médecin, coiffeur, plombier,...) et par région ou ville (Nouméa, Koumac,..).

La recherche affiche les résultats avec quelques informations pour chaque élément : Nom, prénom, numéro de téléphone et adresse mail...

En cliquant sur une icône de modification d'un élément, on peut accéder à une fiche plus détaillée (popup) ou on pourra modifier des informations et les enregistrer.

On peut aussi avoir un bouton ajouter qui permet de créer un professionnel en remplissant des champs : Nom, prénom.... et surtout type d'activité et la ville.

Je te laisse le choix de me proposer une interface graphique et de rajouter des informations que tu juges nécessaires. Tu peux t'inspirer de https://rendezvous.nc/ pour l'interface et le fonctionnement

J'aimerais que l'application soit développée avec les technologies Java, SpringBoot et Angular avec une base de données Postgres :

-Utiliser Intellij ultimate pour le développement des deux parties : Front et Back
- Utiliser Hibernate/JPA pour les entités avec les annotations et bien commenter chaque champ stp ( J'aimerais aussi que tu implémentes des champs de type Enum aussi, des dates et des relations avec d'autres tables). Chaque entité doit avoir les champs: date de création, date de mise à jour, l'utilisateur de création et l'utilisateur de mise à jour.
- Utiliser lombok pour générer les getters et setters
- Utiliser liquibase ou flyway pour générer les scripts de livraison de la base de données ( ça peut être fait en 2eme temps)
- Utiliser des DTO pour communiquer avec le Front ( que les informations nécessaires sont envoyées)
- Utiliser Maven pour le packaging -> Toute dépendance dans le POM doit être justifiée et utile
- Bien structurer ton code avec des packages et utiliser des noms de fonctions compréhensibles avec des commentaires pour compréhension.
- Le code doit être disponible sur Github

## Plan de réalisation

Objectif : apprendre la stack, pas livrer vite. Chaque étape se termine par un point de contrôle vérifiable.
Lecture recommandée : une section à la fois, dans l'ordre.

---

### 1. La stack expliquée à un développeur PHP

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

#### Différences de fond à intégrer

- **Java est compilé et typé statiquement.** Le code est compilé en bytecode avant exécution. Une erreur de type bloque la compilation. En PHP elle apparaît à l'exécution.
- **Le serveur tourne en continu.** Pas de cycle « une requête = un script ». L'application démarre une fois et garde son état en mémoire. Il faut redémarrer (ou utiliser DevTools) après modification.
- **Injection de dépendances partout.** Spring crée les objets (appelés *beans*) et les injecte via le constructeur. Même principe que le Service Container de Laravel, mais systématique.
- **Annotations.** Les `@Quelquechose` au-dessus d'une classe ou d'un champ sont des métadonnées. Spring et Hibernate les lisent pour configurer le comportement. Équivalent proche : les attributs PHP 8 `#[Route(...)]`.
- **Data Mapper, pas Active Record.** Avec Eloquent, le modèle se sauvegarde lui-même (`$user->save()`). Avec JPA, l'entité est un objet passif. C'est le `Repository` qui sauvegarde (`repository.save(user)`).

---

### 2. Choix techniques à valider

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

### 3. Installation de l'environnement

État constaté sur ta machine : Java 25, Node 22, Angular CLI 21, Docker, Git présents. Maven absent (non bloquant grâce au wrapper).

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

### 4. Architecture cible

```
deveo/
├── README.md                 # Instructions de lancement pour le recruteur
├── annuaire-api/             # Spring Boot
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

### 5. Modèle de données

Modèle validé le 2026-12-06 : voir [`docs/DATA-MODEL.md`](docs/DATA-MODEL.md).
Tables `profession`, `city` (référentiels), `professional` (fiche d'annuaire), `professional_city` (communes d'exercice, plusieurs-à-plusieurs), `app_user` (compte de connexion). Enums `Province`, `ProfessionalStatus`, `UserRole`. Champs d'audit sur toutes les tables.

---

### 6. Étapes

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

#### Répartition du travail

- **Toi** : lancer les commandes de génération, de build et de migration. Lire le code produit. Savoir l'expliquer.
- **L'agent** : écrire le code à l'intérieur des fichiers générés. Expliquer chaque ajout.

#### Outils de génération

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

### 7. Glossaire minimal

| Terme | Définition |
|---|---|
| Bean | Objet créé et géré par Spring, injecté là où on en a besoin |
| Entity | Classe Java liée à une table (≈ Model Eloquent, sans méthode `save()`) |
| DTO | *Data Transfer Object* : objet simple qui ne contient que les champs utiles au front |
| Repository | Interface d'accès aux données. Spring génère l'implémentation |
| JPA | Spécification Java standard de l'ORM. Hibernate en est l'implémentation |
| Lazy loading | Une relation n'est chargée en BDD qu'au moment où on y accède |
| Classpath | Ensemble des classes et bibliothèques disponibles pour l'application |
| `@MappedSuperclass` | Classe parente dont les champs sont recopiés dans les tables des entités filles |

---

### 8. Sources officielles

- Spring Initializr : https://start.spring.io
- Guide Spring « Building REST services » : https://spring.io/guides/tutorials/rest
- Spring Data JPA : https://docs.spring.io/spring-data/jpa/reference/
- Flyway : https://documentation.red-gate.com/flyway
- Lombok : https://projectlombok.org/features/
- Angular : https://angular.dev
- Inspiration UI : https://rendezvous.nc

## Lancement de l'application

État actuel : API Spring Boot (recherche, fiche, création, modification), base PostgreSQL et squelette du front Angular. Notions expliquées : [`docs/GLOSSAIRE.md`](docs/GLOSSAIRE.md) (back), [`docs/FRONT.md`](docs/FRONT.md) (front).

### Prérequis

| Outil | Version | Remarque |
|---|---|---|
| Git | toute version récente | |
| Docker + Docker Compose v2 | Docker Desktop, ou Docker Engine sous Linux / WSL | La commande est `docker compose` (sans tiret) |

Java, Maven et Node.js ne sont **pas** nécessaires sur la machine : tout tourne dans des conteneurs.

### Premier lancement

```bash
git clone https://github.com/Korrighed/nc-main-stack.git
cd nc-main-stack/annuaire-api
cp .env.example .env          # configuration locale, à adapter si besoin
docker compose up -d          # démarre PostgreSQL puis l'API
docker compose logs -f api    # suivre le démarrage, Ctrl+C pour quitter
```

Le premier démarrage télécharge les images Docker, Maven et les dépendances : compter quelques minutes.
Démarrage réussi quand les logs affichent :

```
Successfully applied ... migration(s) to schema "public"
Started AnnuaireApiApplication in ... seconds
```

Au démarrage, Flyway crée le schéma et les données de référence. Aucune action manuelle sur la base.

### Lancer le front

Depuis `annuaire-api/` :

```bash
cd ../annuaire-front
docker compose run --rm front npm ci   # premier lancement seulement : installe node_modules/
docker compose up -d                   # lance ng serve
docker compose logs -f front           # attendre l'URL Local: http://localhost:4200/
```

Puis ouvrir http://localhost:4200. `npm ci` installe les dépendances exactement selon `package-lock.json` : `node_modules/` n'est pas versionné.

### Vérifier

```bash
# Tables créées par Flyway
docker compose exec db sh -c 'psql -U "$POSTGRES_USER" -d "$POSTGRES_DB" -c "\dt"'

# L'API répond : liste des métiers
curl -i http://localhost:8080/api/professions
```

### Services et ports

| Service | Conteneur | Adresse sur la machine | Rôle |
|---|---|---|---|
| `db` | `annuaire-db` | `localhost:5432` | PostgreSQL 18 |
| `api` | `annuaire-api` | `localhost:8080` | API Spring Boot (Java 25) |
| `front` | `annuaire-front` | `localhost:4200` | Serveur de développement Angular 22 (Node 26) |

Ports modifiables s'ils sont déjà occupés : `POSTGRES_PORT` et `API_PORT` dans `annuaire-api/.env`, `FRONT_PORT` dans un `annuaire-front/.env` (facultatif). Les ports ne sont exposés que sur `127.0.0.1`.

### Arrêter, relancer, réinitialiser

| Besoin | Commande (depuis `annuaire-api/`) | Effet sur les données |
|---|---|---|
| Arrêter | `docker compose stop` | Conservées |
| Relancer | `docker compose up -d` | Conservées |
| Supprimer les conteneurs | `docker compose down` | Conservées (volume nommé) |
| Repartir de zéro | `docker compose down -v` puis `docker compose up -d` | **Effacées**, recréées par Flyway |

### Développer

Après une modification du code Java ou des ressources :

```bash
docker compose exec api ./mvnw compile
```

DevTools détecte la recompilation et redémarre l'application en moins d'une seconde.
Une migration Flyway déjà appliquée ne doit jamais être modifiée : toute évolution du schéma passe par un nouveau fichier `V<n>__description.sql`.

## Sources des données

| Donnée | Source | Producteur | Mise à jour | Licence |
|---|---|---|---|---|
| Communes, codes INSEE, codes postaux, provinces (migration `V2__insert_cities.sql`) | [Communes de la Nouvelle-Calédonie](https://data.gouv.nc/explore/dataset/communes-nc/information/), data.gouv.nc | Gouvernement de la Nouvelle-Calédonie | 2020-07-29 | [Licence Ouverte v2.0](https://www.etalab.gouv.fr/wp-content/uploads/2017/04/ETALAB-Licence-Ouverte-v2.0.pdf) (Etalab) |

Données extraites une fois le 2026-12-08, puis figées dans la migration. Transformations appliquées : `docs/DATA-MODEL.md` § 10.
