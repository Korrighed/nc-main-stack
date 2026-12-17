# Annuaire de professionnels — Nouvelle-Calédonie

Recherche et gestion de professionnels par métier, commune ou province.
Exercice proposé par un recruteur : Java 25, Spring Boot 4, Angular 22, PostgreSQL 18.

## Lancement rapide

Prérequis : Git et Docker (Compose v2). Java, Maven et Node.js tournent dans des conteneurs.

```bash
git clone https://github.com/Korrighed/nc-main-stack.git
cd nc-main-stack/annuaire-api
cp .env.example .env
docker compose up -d                   # PostgreSQL + API sur localhost:8080

cd ../annuaire-front
docker compose run --rm front npm ci   # premier lancement seulement
docker compose up -d                   # front sur localhost:4200
```

Puis ouvrir http://localhost:4200. Détails, endpoints, réinitialisation : [`annuaire-api/README.md`](annuaire-api/README.md), [`annuaire-front/README.md`](annuaire-front/README.md).

## Organisation du dépôt

| Chemin | Contenu |
|---|---|
| `annuaire-api/` | API Spring Boot + PostgreSQL, stack Docker autonome |
| `annuaire-api/docs/` | Concepts, parcours du code, modèle de données, décisions |
| `annuaire-front/` | Application Angular, stack Docker autonome |
| `annuaire-front/docs/` | Concepts, parcours du code |
| `.formation/` | Suivi d'apprentissage : plan, planning, journal, commandes |
| `.claude/agents/formateur.md` | Agent Claude Code utilisé comme formateur |

## Stack

| Rôle | Technologie | Équivalent Laravel |
|---|---|---|
| Back | Java 25, Spring Boot 4, Maven | PHP, Laravel, Composer |
| Persistance | JPA / Hibernate, Flyway | Eloquent, migrations |
| Base | PostgreSQL 18 | MySQL / PostgreSQL |
| Front | Angular 22, TypeScript, Angular Material (à partir de l'étape 8) | Blade ou SPA Vue/React |
| Environnement | Docker Compose | Sail |

## Démarche

Projet d'apprentissage en partant de PHP/Laravel. Je lance les commandes de génération, de build et de migration. Un agent IA écrit le code, l'explique et vérifie que je l'ai compris (`claude --agent formateur`). Plan et suivi : `.formation/`.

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

## Sources des données

| Donnée | Source | Producteur | Mise à jour | Licence |
|---|---|---|---|---|
| Communes, codes INSEE, codes postaux, provinces (migration `V2__insert_cities.sql`) | [Communes de la Nouvelle-Calédonie](https://data.gouv.nc/explore/dataset/communes-nc/information/), data.gouv.nc | Gouvernement de la Nouvelle-Calédonie | 2020-07-29 | [Licence Ouverte v2.0](https://www.etalab.gouv.fr/wp-content/uploads/2017/04/ETALAB-Licence-Ouverte-v2.0.pdf) (Etalab) |

Données extraites une fois le 2026-12-08, puis figées dans la migration. Transformations appliquées : [`annuaire-api/docs/decisions.md`](annuaire-api/docs/decisions.md) § 5.
