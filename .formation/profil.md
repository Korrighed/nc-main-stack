# Profil apprenant

Maintenu par l'agent `formateur`. Modifiable à la main.

## Étape en cours

Étape 8 — page de recherche + liste, Angular Material, CORS côté API (voir `annuaire-front/docs/concepts.md` et `.formation/plan.md`).

## Objectif

Être capable de construire et d'expliquer seul une application Spring Boot + Angular + PostgreSQL, et de la défendre face à un recruteur.

## Acquis

- PHP, Laravel (MVC, Eloquent, migrations, Form Requests, API Resources).
- Développement web général (HTTP, JSON, SQL, git).
- Docker (installé, usage de base à confirmer).
- 2026-12-06 : réflexe `cp .env.example .env` face à l'erreur d'interpolation de compose.
- 2026-12-06 : lecture des tags Docker (version, OS de base, ex. `18`, `18-alpine`).
- 2026-12-08 : repère seul une erreur de cardinalité (professionnel nomade → plusieurs-à-plusieurs).
- 2026-12-08 : exploiter l'historique des migrations pour montrer la réflexion (données d'abord, puis migration de conversion `ALTER ... USING`).
- 2026-12-08 : obligation de citer la source d'une donnée ouverte (Licence Ouverte v2.0).

## Fragile

- 2026-12-06 : chaîne `.env` → compose → `environment:` → conteneur. Croit que le conteneur lit `.env` directement.
- 2026-12-06 : lancer `docker compose` depuis le bon dossier et depuis le terminal WSL (pas MSYS2).
- 2026-12-06 : rôle de chaque outil au démarrage (Maven compile, Flyway migre, Hibernate valide). Croyait que Maven génère les entités depuis les tables.
- 2026-12-08 : moment où Flyway migre. Croit que la compilation migre ; c'est le démarrage (ou redémarrage DevTools) de l'application.
- 2026-12-08 : flux des couches (controller, DTO, service, mapper, repository). Croyait que le repository appelle les setters et sert les DTO.
- 2026-12-08 : lecture d'une ligne de log Spring (niveau, logger, message).
- 2026-12-08 : origine des annotations (JPA / Hibernate / Spring Data / Lombok) et absence de générateur d'entités en CLI.
- 2026-12-06 : rôle des dépendances `postgresql` (pilote JDBC, pas ORM), `lombok` (génération de code, pas documentation), `devtools` (redémarrage auto, pas compilation).

## Idées fausses corrigées

- 2026-12-06 : Quarkus est un outil Docker → c'est un framework Java concurrent de Spring Boot. Ses Dev Services lancent les conteneurs de dev ; équivalent Spring : `spring-boot-docker-compose`.
- 2026-12-06 : `latest` est juste moins stable → surtout un saut silencieux de version majeure, incompatible avec le volume de données existant.
- 2026-12-08 : « une commune héberge plusieurs métiers » vu comme une limite du `@ManyToOne` → déjà couvert ; la vraie limite était une fiche dans plusieurs communes.
- 2026-12-06 : redémarrer le conteneur applique le correctif mineur → il faut `docker compose pull` puis `docker compose up -d`.
- 2026-12-06 : `down`/`up` (réponse incomplète) → les données survivent grâce au volume nommé, sauf avec `down -v`.

## Notes de calibrage

- 2026-12-06 : aucune connaissance Java, Spring, Maven, Angular déclarée.
- 2026-12-06 : préfère un rythme rapide et un setup cohérent (100 % Docker) aux raccourcis mixtes.
- 2026-12-06 : exige un document de conception (Markdown + Mermaid) validé avant tout code structurel.
- 2026-12-10 : délègue la vérification des endpoints à l'agent (curl), mais garde la compilation.
- 2026-12-08 : exige d'être consulté avant toute écriture de fichier qui dépend d'une décision ouverte (« arrête d'avancer sans moi »).
- 2026-12-08 : apporte ses propres fiches de référence (tailles des champs) ; n'en reprendre que ce qui s'applique.
- 2026-12-08 : veut relire dans IntelliJ (`Alt+0`, `Ctrl+D`) ce que l'agent a écrit avant le commit.
- 2026-12-08 : demande l'équivalent PHP/Next.js de chaque mécanisme Java (cycle de dev, migrations).
- 2026-12-06 : délègue les opérations de mise en place (déplacements, git, docker) à l'agent ; garde la main sur les commandes de génération et de build.
