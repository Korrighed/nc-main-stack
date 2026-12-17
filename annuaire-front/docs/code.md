# Front — code

Où trouver chaque notion dans le projet. Concepts : [concepts.md](concepts.md).
Chemins relatifs à `annuaire-front/`. Ce document grandit avec les étapes 8 (recherche) et 9 (popup).

## 1. Démarrage

```mermaid
flowchart TD
  I["src/index.html<br/>balise vide &lt;app-root&gt;"] --> M["src/main.ts<br/>bootstrapApplication(App, appConfig)"]
  M --> C["src/app/app.config.ts<br/>providers : routeur (HttpClient à l'étape 8)"]
  M --> R["src/app/app.ts<br/>composant racine, sélecteur app-root"]
  R --> T["src/app/app.html<br/>contient &lt;router-outlet&gt;"]
  T --> P["page choisie par src/app/app.routes.ts"]
```

1. Le navigateur charge `src/index.html`. `<app-root>` est vide.
2. `src/main.ts` lance Angular : `bootstrapApplication(App, appConfig)`.
3. Angular remplace `<app-root>` par le composant `App` (`src/app/app.ts`).
4. `<router-outlet>` dans `src/app/app.html` affiche la page de l'URL courante. Aucune route pour l'instant (`app.routes.ts` vide).

| Fichier | Laravel |
|---|---|
| `src/main.ts` | `public/index.php` |
| `src/app/app.config.ts` | `bootstrap/app.php` + service providers |
| `src/app/app.routes.ts` | `routes/web.php` |

`app.config.ts` ne contient pas `provideZoneChangeDetection` : l'application est zoneless.

## 2. Fichiers générés

| Fichier | Rôle | Laravel |
|---|---|---|
| `package.json` | Dépendances et scripts | `composer.json` |
| `package-lock.json` | Versions exactes, versionné | `composer.lock` |
| `node_modules/` | Dépendances installées, non versionné | `vendor/` |
| `angular.json` | Configuration de la CLI : build, serve, test | — |
| `tsconfig*.json` | Options du compilateur TypeScript (`strict`) | — |
| `src/styles.scss` | Styles globaux | `resources/css/app.css` |
| `src/app/app.spec.ts` | Test du composant racine (Vitest) | `tests/` |
| `public/` | Fichiers copiés tels quels (favicon) | `public/` |
| `.editorconfig`, `.prettierrc` | Règles de formatage | `.editorconfig`, Pint |
| `compose.yaml` | `ng serve` dans Docker (écrit à la main) | Sail |

`src/app/app.html` contient la page d'accueil de démonstration d'Angular : remplacée à l'étape 8.

## 3. Docker

`compose.yaml`

| Clé | Valeur | Raison |
|---|---|---|
| `image` | `node:26-slim` | LTS active, compatible Angular 22 |
| `user` | `node` (UID 1000) | Les fichiers créés appartiennent à l'utilisateur WSL |
| `command` | `npx ng serve --host 0.0.0.0 --port 4200` | `0.0.0.0` : sinon le port publié ne répond pas |
| `ports` | `127.0.0.1:4200:4200` | Non exposé sur le réseau local |
| `volumes` | `./:/app` | Code monté en direct : rechargement automatique |

## 4. Structure prévue

```
src/app/
├── core/                    # Sans affichage, une instance
│   ├── models/              # Interfaces TypeScript, jumelles des DTO
│   └── services/            # Appels HTTP
├── features/                # Une fonctionnalité = un dossier
│   ├── search/              # Recherche + liste (étape 8)
│   └── professional-dialog/ # Popup fiche / ajout (étape 9)
└── shared/                  # Composants réutilisables
```

`features/` utilise `shared/` et `core/` ; `core/` ne dépend de rien.

| Front | Back |
|---|---|
| `core/models/` | `dto/` |
| `core/services/` | Les endpoints vus de l'extérieur |
| `features/` | — (affichage) |
