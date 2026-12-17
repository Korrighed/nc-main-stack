# Décisions et migrations — Annuaire des professionnels

Pourquoi le modèle est tel qu'il est, et comment il arrive en base. Le modèle lui-même : [data-model.md](data-model.md).

## 1. Décisions prises

| Date | Décision | Alternative écartée | Raison |
|---|---|---|---|
| 2026-12-06 | Deux tables distinctes : `professional` (fiche d'annuaire) et `app_user` (compte de connexion) | Une seule table `app_user` mêlant fiche et compte | Une fiche se crée sans compte. Un compte a toujours login et mot de passe. Un admin n'a pas de fiche. Chaque table garde des règles simples |
| 2026-12-06 | Un compte `PROFESSIONAL` est lié à exactement une fiche ; une fiche a au plus un compte (un-à-un facultatif) | Plusieurs comptes par fiche | Un professionnel gère sa propre fiche |
| 2026-12-06 | Deux rôles : `ADMIN` et `PROFESSIONAL`, enum `UserRole` sur `app_user` | Pas de rôle | Il existe des comptes administrateurs |
| 2026-12-06 | Table de référence `profession` : liste plate des métiers | Liste hiérarchique (Santé > Kinésithérapeute) | Pas de besoin de sous-catégories. Un niveau suffit, extensible plus tard |
| 2026-12-06 | Communes en table de référence `city`, province en enum sur la commune | Enum des 33 communes ; table `province` | Ajout de commune envisagé plus tard (impossible sans recompiler avec un enum). Les 3 provinces sont figées |
| 2026-12-06 | Métier et commune obligatoires sur une fiche ; adresse facultative | Commune facultative | Consigne : « surtout type d'activité et la ville ». La recherche repose dessus |
| 2026-12-06 | Libellés, noms de commune, emails et logins uniques sans tenir compte de la casse ni des accents | Unicité stricte (`Médecin` ≠ `medecin`) | Éviter les doublons de saisie |
| 2026-12-06 | Les 4 champs d'audit sur toutes les tables, remplis automatiquement. `created_by` / `updated_by` = `system` tant que la connexion n'existe pas, puis le `login` connecté | Dates seules (comme `timestamps()` de Laravel) | Exigence explicite de la consigne |
| 2026-12-06 | ~~Téléphone stocké sur 6 chiffres exactement, sans indicatif~~ Remplacée le 2026-12-08 | Format international stocké | Application calédonienne : numéro local uniquement |
| 2026-12-06 | Authentification par une bibliothèque, implémentée plus tard dans le plan | Authentification maison | Sécurité : ne pas réinventer le hachage ni les sessions |
| 2026-12-06 | Un code postal par commune | Table des codes postaux | Confirmé par la source officielle : un seul code par commune (§ 5) |
| 2026-12-06 | Une fiche peut être désactivée (enum `ProfessionalStatus`) ou supprimée définitivement | Suppression seule ; désactivation seule | Désactiver garde l'historique ; supprimer corrige une erreur de saisie |
| 2026-12-06 | Suppression d'une fiche refusée si un compte y est lié : on la désactive à la place | Suppression en cascade du compte | Ne jamais supprimer un compte par effet de bord |
| 2026-12-06 | Communes extraites une fois de l'API data.gouv.nc vers la migration `V2` | Appel de l'API à l'exécution | Le projet doit démarrer hors ligne, à l'identique chez le recruteur |
| 2026-12-06 | Poya, à cheval sur deux provinces, devient deux lignes : `Poya Nord` (`NORD`) et `Poya Sud` (`SUD`), même code INSEE et même code postal | Une seule ligne rattachée à une province ; table de liaison commune ↔ province | Chaque fiche est localisée du bon côté. Une recherche par province reste exacte |
| 2026-12-08 | ~~Téléphone calédonien seul~~ Élargi le 2026-12-10. Téléphone stocké brut au format E.164 : `+687` puis 6 chiffres, sans espace (`+687271104`). Le front ajoute `+687` à la saisie ; l'API valide strictement. Migration `V6`, qui convertit les fiches existantes | 6 chiffres sans indicatif ; normalisation par un service du back | Donnée brute autonome, utilisable telle quelle (lien `tel:`, SMS, export). Le front est la seule source de saisie : normaliser côté back est un bonus |
| 2026-12-10 | Téléphone international accepté : E.164 général, `+` puis 7 à 15 chiffres, le premier différent de 0 (`varchar(16)`). Le front pré-remplit `+687`, modifiable. Migration `V7` | Calédonien seul (`+687` + 6 chiffres) | Professionnels joignables depuis l'étranger. 15 chiffres : maximum de la norme E.164 ; 7 : minimum choisi par nous, aucune norme ne le fixe |
| 2026-12-08 | Nom et prénom en `varchar(255)`, sans restriction de caractères (seul le vide est refusé) | 35 (référence britannique), 64, 100 | Aucune norme. Ne pas refuser de vrais noms longs ou composés (W3C) |
| 2026-12-08 | Mot de passe : comportement par défaut de BCrypt et de Spring Security, sans règle maison | Règle de longueur NIST appliquée à la main | Ne pas réinventer ce que la bibliothèque gère |
| 2026-12-08 | Même taille maximale en base, dans la validation du back et dans le formulaire front (RI-15) | Tailles libres par couche | Une saisie acceptée par le front ne doit jamais être rejetée par la base |
| 2026-12-08 | Communes et métiers en deux migrations distinctes (`V2`, `V3`) | Une seule migration de référentiels | Une source par fichier : la mention de licence ne couvre que les communes ; chaque liste se corrige séparément |
| 2026-12-06 | Noms à article réécrits : `L'Île-des-Pins`, `Le Mont-Dore` | Format de la source (`Île-des-Pins (L')`) | Plus naturel à l'affichage |
| 2026-12-08 | Une fiche exerce dans **une ou plusieurs** communes : relation plusieurs-à-plusieurs par la table de liaison `professional_city`. Remplace `professional.city_id` | Commune principale (`city_id`) + zones d'intervention séparées | Professionnels nomades (plusieurs communes). Une seule notion de commune : recherche simple |
| 2026-12-08 | Table de liaison sans entité ni champs d'audit (`@ManyToMany` simple) | Entité `ProfessionalCity` avec audit | La consigne exige l'audit sur les entités ; la liaison n'en est pas une. L'audit de la fiche suffit |
| 2026-12-08 | « Au moins une commune par fiche » vérifié par l'API, pas par la base | Contrainte SQL | Une contrainte SQL porte sur une ligne ; elle ne peut pas exiger l'existence de lignes dans une autre table sans trigger |

## 2. Fiche et compte

### Qui a quoi

```mermaid
flowchart LR
  subgraph FICHES["PROFESSIONAL : fiches d'annuaire"]
    F1[Marie, médecin]
    F2[Paul, coiffeur]
  end
  subgraph COMPTES["APP_USER : comptes de connexion"]
    A1["admin1 (ADMIN)"]
    A2["mwamytan (PROFESSIONAL)"]
  end
  A2 --> F1
```

- Marie a une fiche et un compte : elle pourra modifier sa fiche elle-même.
- Paul a une fiche sans compte : créée par un admin, visible dans l'annuaire.
- `admin1` a un compte sans fiche : il administre, il n'apparaît pas dans l'annuaire.

### Où placer la clé de la relation un-à-un

La clé étrangère `professional_id` est dans `app_user`, avec une contrainte `UNIQUE` :

- `UNIQUE` empêche deux comptes de pointer la même fiche : c'est ce qui rend la relation un-à-un.
- Placée côté compte, elle reste vide pour un `ADMIN`, sans colonne inutile côté fiche.
- La fiche existe d'abord, le compte vient ensuite : on crée un professionnel avant de lui ouvrir un accès.

## 3. Tailles des champs

| Champ | Taille | Fondement |
|---|---|---|
| `email` | 254 | Longueur maximale d'une adresse : RFC 3696, erratum 1690 (https://errata.rfc-editor.org/eid1690) |
| `phone` | 16 | `+` + 15 chiffres au plus : maximum de la norme E.164 (UIT). Un numéro calédonien en utilise 9 (`+687` + 6 chiffres, plan fermé déposé à l'UIT par l'OPT) |
| `last_name`, `first_name` | 255 | Aucune norme. Le W3C recommande de ne pas limiter la taille des noms (https://www.w3.org/International/questions/qa-personal-names) |
| `address` | 255 | Aucune norme confirmée ; une seule ligne libre |

## 4. Texte en français : accents, casse, doublons

| Problème | Exemple | Réponse | Où |
|---|---|---|---|
| Stocker les accents sans les abîmer | `Médecin` devient `MÃ©decin` | Encodage UTF-8 de bout en bout. Base déjà en `UTF8` (vérifié) | Base, API (JSON), front |
| Empêcher les doublons de saisie | `Médecin`, `medecin`, `MÉDECIN` | Collation `fr_ci_ai` sur la colonne + contrainte `UNIQUE` | Migration |
| Trouver sans taper les accents | Saisir `medecin` trouve `Médecin` | Même collation : la comparaison ignore casse et accents | Requêtes de recherche |

**Collation** : règle de comparaison et de tri du texte. PostgreSQL permet d'en déclarer une « insensible à la casse et aux accents » (*case-insensitive, accent-insensitive*, d'où `ci_ai`), fournie par la bibliothèque ICU :

```sql
CREATE COLLATION fr_ci_ai (provider = icu, locale = 'fr-u-ks-level1', deterministic = false);
```

Vérifié le 2026-12-06 sur le conteneur `postgres:18` (test annulé, rien de créé) :

- `'medecin' = 'Médecin'` → vrai ;
- `LIKE 'MEDE%'` trouve `Médecin` (pris en charge depuis PostgreSQL 18) ;
- insérer `MEDECIN` après `Médecin` → refusé par la contrainte `UNIQUE`.

**Pourquoi pas seulement côté Java** : une annotation sur l'entité (`@Column(unique = true)`) ne crée rien en base avec `ddl-auto: validate`, et ignorerait de toute façon casse et accents. La règle doit vivre dans le schéma, donc dans la migration Flyway. Côté Java, on normalise la saisie (espaces superflus retirés) et on traduit l'erreur de doublon en message lisible.

## 5. Persistance et migrations

| Migration | Contenu | Étape du plan |
|---|---|---|
| `V1__create_reference_tables.sql` | Collation `fr_ci_ai`, tables `profession`, `city` | 2 |
| `V2__insert_cities.sql` | 34 lignes de communes (source ci-dessous, citée en tête du fichier) | 3 |
| `V3__insert_professions.sql` | Liste des métiers | 3 |
| `V4__create_professional.sql` | Tables `professional` et `professional_city`, clés étrangères | 4 |
| `V5__insert_professional_samples.sql` | Fiches de démonstration, téléphones sur 6 chiffres | 4 |
| `V6__phone_e164.sql` | Téléphone au format E.164 (`char(10)`, nouveau `CHECK`) ; convertit les fiches de `V5` | 4 |
| `V7__phone_international.sql` | Téléphone E.164 général (`varchar(16)`, nouveau `CHECK`) ; les fiches existantes restent valides | 6 |
| `V8__create_app_user.sql` | Table `app_user` | Étape authentification (à placer dans le plan) |

- Le schéma appartient à Flyway. Hibernate se contente de le vérifier au démarrage (`ddl-auto: validate`).
- Une migration appliquée n'est jamais modifiée : toute évolution = nouvelle migration.
- `app_user` arrive avec l'authentification : inutile de la créer avant que la connexion existe.
- Volume attendu : 33 communes, une trentaine de métiers, quelques dizaines de fiches de démonstration.

### Source des communes

| Élément | Valeur |
|---|---|
| Jeu de données | *Communes de la Nouvelle-Calédonie*, Gouvernement de la Nouvelle-Calédonie |
| Page | https://data.gouv.nc/explore/dataset/communes-nc/information/ |
| API | `https://data.gouv.nc/api/explore/v2.1/catalog/datasets/communes-nc/records?limit=100` |
| Licence | Licence Ouverte v2.0 (Etalab) : réutilisation libre avec mention de la source |
| Producteur | Gouvernement de la Nouvelle-Calédonie |
| Dernière mise à jour des données | 2020-07-29 (métadonnées de l'API) |
| Contenu vérifié le 2026-12-06, extrait le 2026-12-08 | 33 communes, un code postal chacune, champs `nom_commune`, `nom_minus`, `code_com`, `code_post`, `province` |

Correspondance avec la table `city` :

| Source | Colonne | Transformation |
|---|---|---|
| `nom_minus` | `name` | Aucune, sauf `Île-des-Pins (L')` → `L'Île-des-Pins`, `Mont-Dore (Le)` → `Le Mont-Dore`, `Poya` → `Poya Nord` et `Poya Sud` |
| `code_com` | `insee_code` | Aucune |
| `code_post` | `postal_code` | Aucune |
| `province` | `province` | `province Sud` → `SUD`, `province Nord` → `NORD`, `province des îles Loyauté` → `ILES_LOYAUTE`. Poya : une ligne par province |

Extraction : l'API est appelée **une fois**, à l'écriture de `V2`. La licence impose de citer le producteur et la date de mise à jour : mention en tête de `V2` et dans le README (§ « Sources des données »). Le résultat est figé en SQL dans la migration. L'application n'appelle jamais l'API à l'exécution.

```mermaid
flowchart LR
  A["API data.gouv.nc"] -->|"extraction unique (curl)"| B["V2__insert_cities.sql"]
  B -->|"Flyway au démarrage"| C[(table city)]
  D[Application] --> C
```

## 6. Questions ouvertes

Aucune. Toutes les questions ont été tranchées (§ 1).
