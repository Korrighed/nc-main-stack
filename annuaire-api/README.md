# annuaire-api

API REST Spring Boot 4 (Java 25) + PostgreSQL 18, lancée entièrement dans Docker.

## Documentation

| Fichier | Contenu |
|---|---|
| [docs/concepts.md](docs/concepts.md) | Cours : Spring, JPA, Flyway, validation, transactions (équivalents Laravel) |
| [docs/code.md](docs/code.md) | Code : ordre de lecture, requête par requête |
| [docs/data-model.md](docs/data-model.md) | Modèle de données : tables, champs, règles d'intégrité |
| [docs/decisions.md](docs/decisions.md) | Décisions de conception, migrations, source des communes |

## Lancer

```bash
cp .env.example .env          # configuration locale, à adapter si besoin
docker compose up -d          # démarre PostgreSQL puis l'API
docker compose logs -f api    # suivre le démarrage, Ctrl+C pour quitter
```

Premier démarrage : quelques minutes (images Docker, Maven, dépendances). Démarrage réussi quand les logs affichent :

```
Successfully applied ... migration(s) to schema "public"
Started AnnuaireApiApplication in ... seconds
```

Flyway crée le schéma et les données de référence au démarrage. Aucune action manuelle sur la base.

## Endpoints

| Méthode | URL | Réponse |
|---|---|---|
| `GET` | `/api/professionals?professionId=&cityId=&province=` | Fiches actives, filtres facultatifs (`province` : `SUD`, `NORD`, `ILES_LOYAUTE`) |
| `GET` | `/api/professionals/{id}` | Fiche détaillée, 404 si inconnue |
| `POST` | `/api/professionals` | 201 + `Location`, 400 si invalide, 409 si email pris |
| `PUT` | `/api/professionals/{id}` | 200, mêmes erreurs + 404 |
| `GET` | `/api/professions` | Métiers, triés par libellé |
| `GET` | `/api/cities` | Communes, triées par nom |

Erreurs au format ProblemDetail (RFC 9457), messages en français. Requêtes d'essai : `http/search.http`, `http/write.http` (client HTTP d'IntelliJ).

## Vérifier

```bash
docker compose exec db sh -c 'psql -U "$POSTGRES_USER" -d "$POSTGRES_DB" -c "\dt"'   # tables
curl -i http://localhost:8080/api/professions                                       # l'API répond
```

## Services

| Service | Conteneur | Adresse | Rôle |
|---|---|---|---|
| `db` | `annuaire-db` | `localhost:5432` | PostgreSQL 18 |
| `api` | `annuaire-api` | `localhost:8080` | API Spring Boot |

Ports modifiables dans `.env` (`POSTGRES_PORT`, `API_PORT`). Exposés sur `127.0.0.1` seulement.

## Arrêter, réinitialiser

| Besoin | Commande | Données |
|---|---|---|
| Arrêter | `docker compose stop` | Conservées |
| Relancer | `docker compose up -d` | Conservées |
| Supprimer les conteneurs | `docker compose down` | Conservées (volume nommé) |
| Repartir de zéro | `docker compose down -v` puis `docker compose up -d` | **Effacées**, recréées par Flyway |

## Développer

```bash
docker compose exec api ./mvnw compile
```

DevTools détecte la recompilation et redémarre l'application en moins d'une seconde.
Une migration appliquée ne se modifie jamais : toute évolution du schéma = nouveau fichier `V<n>__description.sql`.
