# annuaire-front

Interface Angular 22 de l'annuaire, servie par `ng serve` dans Docker (Node 26). Aucun Node.js requis sur la machine.

## Documentation

| Fichier | Contenu |
|---|---|
| [docs/concepts.md](docs/concepts.md) | Cours : SPA, CORS, composant, TypeScript, SCSS, signals, services, HttpClient (équivalents Laravel) |
| [docs/code.md](docs/code.md) | Code : démarrage, fichiers générés, structure du projet |

## Lancer

L'API doit tourner (voir [`../annuaire-api/README.md`](../annuaire-api/README.md)).

```bash
docker compose run --rm front npm ci   # premier lancement seulement : installe node_modules/
docker compose up -d                   # lance ng serve
docker compose logs -f front           # attendre l'URL Local: http://localhost:4200/
```

Puis ouvrir http://localhost:4200. `npm ci` installe les versions exactes de `package-lock.json`.

| Service | Conteneur | Adresse |
|---|---|---|
| `front` | `annuaire-front` | `localhost:4200` (port modifiable : `FRONT_PORT` dans un `.env` facultatif) |

## Commandes

À lancer dans le conteneur : `docker compose exec front npx ng ...`

| Action | Commande | Laravel |
|---|---|---|
| Générer un composant | `ng generate component features/search` | `php artisan make:*` |
| Générer un service | `ng generate service core/services/professional` | — |
| Ajouter une bibliothèque Angular | `ng add @angular/material` | `composer require` |
| Lancer les tests (Vitest) | `ng test` | `php artisan test` |
| Build de production | `ng build` → `dist/` | — |

Arrêter : `docker compose down`. Une sauvegarde dans l'éditeur recompile et recharge la page automatiquement.
