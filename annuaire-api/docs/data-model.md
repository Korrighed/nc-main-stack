# Modèle de données — Annuaire des professionnels

Statut : validé (2026-12-06), révisé (2026-12-08 : communes d'exercice multiples ; 2026-12-10 : téléphone international).

Tables, champs, types et règles, fixés **avant** les entités et les migrations. En cas d'écart avec le code, ce document fait foi.
Décisions et migrations : [decisions.md](decisions.md).

> Les migrations `V1` à `V7` citent l'ancien chemin `docs/DATA-MODEL.md` (fichiers figés : Flyway refuse toute modification). Correspondance : ancien § 1 → `decisions.md` § 1, ancien § 10 → `decisions.md` § 5, ancien § 5 → § 4 ci-dessous.

## 1. Vue d'ensemble

```mermaid
erDiagram
  PROFESSION ||--o{ PROFESSIONAL : "exercée par"
  PROFESSIONAL ||--|{ PROFESSIONAL_CITY : "exerce dans"
  CITY ||--o{ PROFESSIONAL_CITY : "accueille"
  PROFESSIONAL |o--o| APP_USER : "gérée par"
  PROFESSION {
    bigint id PK
    varchar label UK "Médecin, Coiffeur..."
  }
  CITY {
    bigint id PK
    varchar name UK "Nouméa, Koumac..."
    char insee_code "98818, UK avec province"
    char postal_code "98800"
    varchar province "enum Province"
  }
  PROFESSIONAL {
    bigint id PK
    varchar last_name
    varchar first_name
    varchar phone "E.164 : +687271104"
    varchar email UK
    varchar address "facultatif"
    varchar status "enum ProfessionalStatus"
    bigint profession_id FK
  }
  PROFESSIONAL_CITY {
    bigint professional_id PK, FK
    bigint city_id PK, FK
  }
  APP_USER {
    bigint id PK
    varchar login UK
    varchar password_hash
    varchar role "enum UserRole"
    bigint professional_id FK "UK, facultatif"
  }
```

Lecture des cardinalités :

| Relation | Lecture | JPA | Eloquent |
|---|---|---|---|
| `PROFESSION` → `PROFESSIONAL` | Une fiche a **un** métier. Un métier est partagé par **zéro ou plusieurs** fiches | `@ManyToOne` sur `Professional` | `belongsTo` |
| `PROFESSIONAL` ↔ `CITY` | Une fiche exerce dans **une ou plusieurs** communes. Une commune accueille **zéro ou plusieurs** fiches. La table `PROFESSIONAL_CITY` stocke les paires | `@ManyToMany` + `@JoinTable` sur `Professional` | `belongsToMany` (table pivot) |
| `PROFESSIONAL` ↔ `APP_USER` | Une fiche a **zéro ou un** compte. Un compte a **zéro ou une** fiche ([decisions.md](decisions.md) § 2) | `@OneToOne` sur `AppUser` | `belongsTo` + `hasOne` |

La « région » de la consigne = la province de la commune.
Champs d'audit omis du diagramme pour la lisibilité. Ils sont présents dans toutes les tables (§ 3), sauf la table de liaison `professional_city`.

## 2. Deux familles de tables

```mermaid
flowchart LR
  subgraph REF["Référentiels : remplis par Flyway, lecture seule dans l'interface"]
    P[PROFESSION]
    C[CITY]
  end
  subgraph METIER["Données métier : créées et modifiées depuis l'interface"]
    F[PROFESSIONAL]
    L[PROFESSIONAL_CITY]
    U[APP_USER]
  end
  P --> F
  F --> L
  C --> L
  U --> F
```

- **Référentiels** : listes fermées alimentant les filtres de recherche et les listes déroulantes du formulaire. Équivalent Laravel : tables remplies par un seeder.
- **Données métier** : ce que l'interface crée, modifie et supprime.

## 3. Champs d'audit communs

Exigence de la consigne : « date de création, date de mise à jour, l'utilisateur de création et l'utilisateur de mise à jour ».

| Champ | Type SQL | Obligatoire | Règle | Exemple |
|---|---|---|---|---|
| `created_at` | `timestamptz` | oui | Rempli à l'insertion, jamais modifié ensuite | `2026-12-06 10:15:00+11` |
| `updated_at` | `timestamptz` | oui | Rempli à l'insertion, mis à jour à chaque modification | `2026-12-07 08:00:00+11` |
| `created_by` | `varchar(100)` | oui | Rempli à l'insertion, jamais modifié ensuite | `system` |
| `updated_by` | `varchar(100)` | oui | Mis à jour à chaque modification | `admin1` |

- `timestamptz` (*timestamp with time zone*) : PostgreSQL stocke l'instant en UTC et le convertit à l'affichage. Évite les ambiguïtés de fuseau (Nouméa = UTC+11).
- `created_by` / `updated_by` : `system` tant que la connexion n'existe pas, puis le `login` du compte connecté.
- Laravel : `timestamps()` ne fournit que les deux dates. Les deux auteurs demandent un package tiers. Spring Data JPA gère les quatre (*auditing*).

Factorisation côté Java : une classe parente commune aux entités. Elle ne correspond à aucune table ; ses champs sont recopiés dans chaque table fille.

```mermaid
classDiagram
  class BaseEntity {
    <<abstract>>
    createdAt
    updatedAt
    createdBy
    updatedBy
  }
  BaseEntity <|-- Profession
  BaseEntity <|-- City
  BaseEntity <|-- Professional
  BaseEntity <|-- AppUser
```

Équivalent Laravel : `$table->timestamps()` dans la migration + un trait partagé par les modèles.

## 4. Entités

### PROFESSION

Stockage : base PostgreSQL, table `profession`. Référentiel.

| Champ | Type SQL | Obligatoire | Contrainte / règle | Exemple |
|---|---|---|---|---|
| `id` | `bigint` identité | oui | Clé primaire, générée par la base | `1` |
| `label` | `varchar(100)` collation `fr_ci_ai` | oui | Unique, insensible à la casse et aux accents ([decisions.md](decisions.md) § 4) | `Médecin généraliste` |

### CITY

Stockage : base PostgreSQL, table `city`. Référentiel : les 33 communes de Nouvelle-Calédonie, soit 34 lignes (Poya en deux parties).

Une ligne de `city` est une **commune dans une province**. Pour 32 communes, c'est la commune entière. Poya, coupée par la limite Nord / Sud, donne deux lignes.

| Champ | Type SQL | Obligatoire | Contrainte / règle | Exemple |
|---|---|---|---|---|
| `id` | `bigint` identité | oui | Clé primaire | `1` |
| `name` | `varchar(100)` collation `fr_ci_ai` | oui | Unique. Nom avec accents (`nom_minus` de la source) | `Koumac` |
| `insee_code` | `char(5)` | oui | Code officiel de la commune (`code_com`), stable : sert de clé pour resynchroniser avec la source. Unique **avec** `province` (Poya : même code, deux provinces) | `98812` |
| `postal_code` | `char(5)` | oui | 5 chiffres, commence par `988` (`code_post`) | `98850` |
| `province` | `varchar(20)` | oui | Valeur de l'enum `Province` | `NORD` |

### PROFESSIONAL

Stockage : base PostgreSQL, table `professional`. Donnée métier : la fiche d'annuaire.

| Champ | Type SQL | Obligatoire | Contrainte / règle | Exemple |
|---|---|---|---|---|
| `id` | `bigint` identité | oui | Clé primaire | `42` |
| `last_name` | `varchar(255)` | oui | Non vide. Tous caractères acceptés | `Wamytan` |
| `first_name` | `varchar(255)` | oui | Non vide. Tous caractères acceptés | `Rose-Marie` |
| `phone` | `varchar(16)` | oui | Un seul numéro. Format E.164 : `+`, indicatif pays, numéro, sans espace (7 à 15 chiffres). Le front pré-remplit `+687` et affiche `+687 27 11 04` | `+687271104` |
| `email` | `varchar(254)` collation `fr_ci_ai` | oui | Un seul email. Format valide, unique | `m.wamytan@exemple.nc` |
| `address` | `varchar(255)` | non | Rue et numéro, texte libre. Les communes d'exercice sont dans `professional_city` | `12 rue de l'Alma` |
| `status` | `varchar(20)` | oui | Valeur de l'enum `ProfessionalStatus`. Défaut `ACTIVE` | `ACTIVE` |
| `profession_id` | `bigint` | oui | Clé étrangère → `profession.id` | `1` |

### PROFESSIONAL_CITY

Stockage : base PostgreSQL, table `professional_city`. Table de liaison : une ligne = « telle fiche exerce dans telle commune ».

| Champ | Type SQL | Obligatoire | Contrainte / règle | Exemple |
|---|---|---|---|---|
| `professional_id` | `bigint` | oui | Clé étrangère → `professional.id`. Suppression de la fiche = suppression de ses lignes (`ON DELETE CASCADE`) | `42` |
| `city_id` | `bigint` | oui | Clé étrangère → `city.id`. Pas de cascade : une commune utilisée ne se supprime pas | `5` |

- Clé primaire composite `(professional_id, city_id)` : une même commune ne peut pas être liée deux fois à la même fiche.
- Pas d'entité Java ni de champs d'audit : JPA la gère seule via `@ManyToMany` + `@JoinTable` sur `Professional`. Équivalent Laravel : table pivot de `belongsToMany`, sans modèle.
- Exemple : un kinésithérapeute à Nouméa et au Mont-Dore = deux lignes `(42, Nouméa)`, `(42, Le Mont-Dore)`.

### APP_USER

Stockage : base PostgreSQL, table `app_user`. Donnée métier : le compte de connexion.
Nom `app_user` et non `user` : `user` est un mot réservé de PostgreSQL.

| Champ | Type SQL | Obligatoire | Contrainte / règle | Exemple |
|---|---|---|---|---|
| `id` | `bigint` identité | oui | Clé primaire | `7` |
| `login` | `varchar(50)` collation `fr_ci_ai` | oui | Unique | `mwamytan` |
| `password_hash` | `varchar(100)` | oui | Empreinte BCrypt, jamais le mot de passe en clair | `$2a$10$...` |
| `role` | `varchar(20)` | oui | Valeur de l'enum `UserRole` | `PROFESSIONAL` |
| `professional_id` | `bigint` | selon le rôle | Clé étrangère → `professional.id`, unique. Obligatoire si `PROFESSIONAL`, vide si `ADMIN` | `42` |

`varchar(100)` pour `password_hash` : une empreinte BCrypt fait 60 caractères ; la marge couvre un changement d'algorithme. Règles de saisie du mot de passe : celles de BCrypt et de Spring Security par défaut.

## 5. Enums

Stockés en texte (nom de la constante), jamais par position : ajouter une valeur ne décale pas les données existantes.

| Enum | Valeurs | Utilisé par |
|---|---|---|
| `Province` | `SUD`, `NORD`, `ILES_LOYAUTE` | `city.province` |
| `UserRole` | `ADMIN`, `PROFESSIONAL` | `app_user.role` |
| `ProfessionalStatus` | `ACTIVE`, `INACTIVE` | `professional.status` |

Cycle de vie d'une fiche :

```mermaid
stateDiagram-v2
  [*] --> ACTIVE : création par un ADMIN
  ACTIVE --> INACTIVE : désactivation
  INACTIVE --> ACTIVE : réactivation
  ACTIVE --> [*] : suppression (aucun compte lié)
  INACTIVE --> [*] : suppression (aucun compte lié)
```

- `INACTIVE` : la fiche reste en base, masquée de la recherche publique.
- Suppression : définitive, réservée aux `ADMIN`, refusée si un compte est lié à la fiche. Dans ce cas, on désactive.

Droits prévus par rôle (appliqués quand l'authentification sera en place) :

| Action | Visiteur | `PROFESSIONAL` | `ADMIN` |
|---|---|---|---|
| Rechercher, consulter les fiches | oui | oui | oui |
| Modifier une fiche | non | la sienne | toutes |
| Créer une fiche | non | non | oui |
| Désactiver / réactiver une fiche | non | non | oui |
| Supprimer une fiche | non | non | oui, si aucun compte lié |
| Gérer les comptes | non | non | oui |

## 6. Recherche

Exigence : rechercher par métier et par région ou commune. Afficher nom, prénom, téléphone, email.

```mermaid
flowchart LR
  F1["Filtre métier (optionnel)"] --> Q[Requête]
  F2["Filtre commune (optionnel)"] --> Q
  F3["Filtre province (optionnel)"] --> Q
  Q --> J["professional JOIN profession JOIN professional_city JOIN city"]
  J --> D["DISTINCT : une ligne par fiche"]
  D --> R["Résultats : nom, prénom, téléphone, email, métier, communes"]
```

- La recherche ne lit que les fiches. `app_user` n'intervient pas : un admin n'apparaît jamais.
- Seules les fiches `status = 'ACTIVE'` apparaissent dans la recherche publique.
- Les filtres se combinent (ET logique). Aucun filtre = toutes les fiches.
- Filtre commune : fiches qui exercent **au moins** dans cette commune.
- Le filtre province passe par les communes : fiches qui exercent dans au moins une commune de cette province.
- `DISTINCT` obligatoire : sans lui, une fiche présente dans 3 communes du Sud sort 3 fois pour « province Sud ».
- Filtre commune « Poya » : propose `Poya Nord` et `Poya Sud` séparément dans la liste ; regrouper par `insee_code` si un filtre « toute la commune » est voulu plus tard.
- Rien de `app_user` (login, empreinte) n'est jamais renvoyé par la recherche.

## 7. Règles d'intégrité

| ID | Règle | Où elle est appliquée |
|---|---|---|
| RI-01 | Libellé de métier, nom de commune, email de fiche, login : uniques sans tenir compte de la casse ni des accents | Collation `fr_ci_ai` + `UNIQUE` (migration) + message clair renvoyé au front |
| RI-02 | Une fiche référence un métier existant ; chaque commune liée existe | Clés étrangères `NOT NULL` (migration) |
| RI-03 | Un métier ou une commune utilisés ne peuvent pas être supprimés | Clés étrangères sans `ON DELETE CASCADE` (migration) |
| RI-04 | Une fiche a au plus un compte | `UNIQUE` sur `app_user.professional_id` (migration) |
| RI-05 | Un compte `PROFESSIONAL` a une fiche ; un compte `ADMIN` n'en a pas | `CHECK ((role = 'PROFESSIONAL') = (professional_id IS NOT NULL))` (migration) + validation (service) |
| RI-06 | Champs obligatoires non vides, email au format valide | Validation des DTO entrants (API) + `NOT NULL` (migration) |
| RI-07 | Province et rôle stockés appartiennent à leur enum | `@Enumerated(EnumType.STRING)` (entité) + contrainte `CHECK` (migration) |
| RI-08 | Le téléphone est au format E.164 : `+` puis 7 à 15 chiffres, le premier différent de 0 | Validation du DTO `@Pattern(regexp = "^\\+[1-9][0-9]{6,14}$")` (API) + `CHECK (phone ~ '^\+[1-9][0-9]{6,14}$')` (migration). Le front pré-remplit `+687` et retire les espaces avant envoi |
| RI-09 | `created_at` et `created_by` ne changent jamais après insertion | Auditing JPA, colonnes non modifiables (entité) |
| RI-10 | Le mot de passe n'est jamais stocké ni renvoyé en clair | Hachage BCrypt avant enregistrement (service) ; absent des DTO de sortie |
| RI-11 | Une fiche liée à un compte ne peut pas être supprimée | Clé étrangère `app_user.professional_id` sans `ON DELETE CASCADE` (migration) + message « désactivez la fiche » (service) |
| RI-12 | Un couple (code INSEE, province) est unique | `UNIQUE (insee_code, province)` (migration) |
| RI-13 | Une fiche exerce dans au moins une commune | Validation du DTO entrant (`@NotEmpty` sur la liste des communes, API). Non garanti par la base |
| RI-14 | Une commune n'est liée qu'une fois à une même fiche | Clé primaire composite `(professional_id, city_id)` (migration) |
| RI-15 | Une même taille maximale par champ dans toutes les couches | Colonne (migration) = `@Size(max = …)` (DTO) = `maxlength` (formulaire Angular) |

Double protection volontaire : la validation API donne un message lisible ; la contrainte SQL garantit la règle même si une donnée arrive par un autre chemin.

