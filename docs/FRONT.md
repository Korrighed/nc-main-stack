# Front Angular — notions du projet

Pour chaque notion : définition, équivalent Laravel quand il existe, et où la trouver dans le projet.
Les schémas Mermaid s'affichent dans l'aperçu Markdown d'IntelliJ et sur GitHub.
Pendant du back : [GLOSSAIRE.md](GLOSSAIRE.md).

Versions : Angular 22, TypeScript 6, Node 26 (dans Docker), Vitest pour les tests.

## Sommaire

1. [Vue d'ensemble : qui parle à qui](#1-vue-densemble--qui-parle-à-qui)
2. [Démarrage d'une application Angular](#2-démarrage-dune-application-angular)
3. [Les fichiers générés](#3-les-fichiers-générés)
4. [Un composant : trois fichiers, trois langages](#4-un-composant--trois-fichiers-trois-langages)
5. [TypeScript : pourquoi](#5-typescript--pourquoi)
6. [SCSS : pourquoi](#6-scss--pourquoi)
7. [Principes de base d'Angular](#7-principes-de-base-dangular)
8. [Communication avec l'API](#8-communication-avec-lapi)
9. [Structure prévue du code](#9-structure-prévue-du-code)
10. [Outillage : npm et la CLI](#10-outillage--npm-et-la-cli)

## 1. Vue d'ensemble : qui parle à qui

Le front et le back sont deux applications séparées. Elles ne partagent que du JSON sur HTTP.

```mermaid
flowchart LR
  subgraph Navigateur
    A[Application Angular<br/>HTML + JS + CSS]
  end
  subgraph Docker annuaire-front
    NG[ng serve<br/>port 4200]
  end
  subgraph Docker annuaire-api
    API[Spring Boot<br/>port 8080]
    DB[(PostgreSQL<br/>port 5432)]
  end
  NG -->|1. sert les fichiers de l'application| A
  A -->|2. requêtes HTTP JSON<br/>/api/professionals...| API
  API -->|3. JSON DTO| A
  API <-->|SQL| DB
```

Point clé : `ng serve` ne fait **que** livrer l'application au navigateur. Ensuite, c'est le navigateur qui appelle l'API, pas le conteneur front.

| Laravel (Blade) | Ce projet (SPA) |
|---|---|
| Le serveur PHP construit le HTML avec les données, page par page | Le serveur livre une seule page vide, Angular la remplit dans le navigateur |
| Un clic = une nouvelle page chargée | Un clic = du JavaScript qui change l'affichage, sans recharger |
| Les données arrivent dans la vue via le controller | Les données arrivent par des appels HTTP vers l'API |

*SPA* (*Single Page Application*) : application d'une seule page HTML, dont le contenu est piloté par JavaScript.

### CORS

Le navigateur charge l'application depuis `localhost:4200` et appelle `localhost:8080`. Ports différents = *origines* différentes. Par sécurité, le navigateur bloque la réponse sauf si l'API l'autorise explicitement : c'est **CORS** (*Cross-Origin Resource Sharing*). On l'autorise côté Spring à l'étape 8.

```mermaid
sequenceDiagram
  participant N as Navigateur (origine localhost:4200)
  participant A as API (localhost:8080)
  N->>A: GET /api/professionals<br/>Origin: http://localhost:4200
  alt CORS non configuré
    A-->>N: 200 sans en-tête CORS
    Note over N: Réponse bloquée par le navigateur
  else CORS configuré
    A-->>N: 200 + Access-Control-Allow-Origin: http://localhost:4200
    Note over N: Réponse transmise à Angular
  end
```

Laravel : `config/cors.php`.

## 2. Démarrage d'une application Angular

```mermaid
flowchart TD
  I[src/index.html<br/>contient la balise vide &lt;app-root&gt;] --> M[src/main.ts<br/>bootstrapApplication]
  M --> C[src/app/app.config.ts<br/>providers : routeur, HttpClient...]
  M --> R[src/app/app.ts<br/>composant racine, sélecteur app-root]
  R --> T[app.html<br/>contient &lt;router-outlet&gt;]
  T --> P[Composant de la page<br/>choisi par app.routes.ts selon l'URL]
```

1. Le navigateur charge `index.html`. La balise `<app-root>` est vide.
2. `main.ts` lance Angular avec `bootstrapApplication(App, appConfig)`.
3. Angular remplace `<app-root>` par le composant `App`.
4. Le template de `App` contient `<router-outlet>` : un emplacement où le routeur affiche la page correspondant à l'URL.

| Angular | Laravel |
|---|---|
| `main.ts` | `public/index.php` |
| `app.config.ts` (providers) | `bootstrap/app.php` + service providers |
| `app.routes.ts` | `routes/web.php` |
| `<router-outlet>` | `@yield('content')` dans un layout |

## 3. Les fichiers générés

Arborescence produite par `ng new` dans `annuaire-front/` :

| Fichier | Rôle | Laravel |
|---|---|---|
| `package.json` | Dépendances et scripts (`npm start`, `npm test`) | `composer.json` |
| `package-lock.json` | Versions exactes installées, à committer | `composer.lock` |
| `node_modules/` | Dépendances installées, jamais committé | `vendor/` |
| `angular.json` | Configuration de la CLI : build, serve, test | — |
| `tsconfig*.json` | Options du compilateur TypeScript (`strict` activé) | — |
| `src/index.html` | La page unique | layout Blade |
| `src/main.ts` | Point d'entrée | `public/index.php` |
| `src/styles.scss` | Styles globaux | `resources/css/app.css` |
| `src/app/app.ts` | Composant racine | — |
| `src/app/app.config.ts` | Services fournis à toute l'application | service providers |
| `src/app/app.routes.ts` | Table des routes | `routes/web.php` |
| `src/app/app.spec.ts` | Test du composant racine (Vitest) | `tests/` |
| `public/` | Fichiers copiés tels quels (favicon) | `public/` |
| `compose.yaml` | Lance `ng serve` dans Docker (écrit à la main) | Sail |

## 4. Un composant : trois fichiers, trois langages

Le **composant** est la brique de base d'Angular : un morceau d'écran avec son comportement. Exemple généré : `src/app/app.ts`.

```ts
@Component({
  selector: 'app-root',          // balise HTML qui affiche ce composant
  templateUrl: './app.html',     // le HTML
  styleUrl: './app.scss',        // le style
  imports: [RouterOutlet],       // composants utilisés dans le template
})
export class App {
  protected readonly title = signal('annuaire-front');   // donnée affichée
}
```

```mermaid
flowchart LR
  TS[app.ts<br/>TypeScript<br/>données et actions] <-->|liaisons de données| H[app.html<br/>template<br/>structure affichée]
  S[app.scss<br/>style limité au composant] --> H
```

| Fichier | Contient | Laravel |
|---|---|---|
| `.ts` | La classe : données, méthodes appelées par les clics | logique du controller pour cette vue |
| `.html` | Le template : HTML + syntaxe Angular | vue Blade |
| `.scss` | Le style **de ce composant seulement** | — |
| `.spec.ts` | Le test du composant | test Feature |

Un composant en utilise d'autres par leur balise : `<app-search-form>` dans le template, et la classe dans `imports`. Comme les composants Blade (`<x-alert>`).

## 5. TypeScript : pourquoi

TypeScript = JavaScript + types. Le navigateur ne comprend que JavaScript : la CLI compile le TypeScript en JavaScript, comme Maven compile Java en bytecode.

| Sans types (JavaScript) | Avec types (TypeScript) |
|---|---|
| `pro.lastNme` : faute de frappe, `undefined` à l'exécution | Erreur de compilation, soulignée dans IntelliJ |
| On devine la forme du JSON reçu | Une interface décrit le JSON, l'autocomplétion suit |
| Refactoriser = chercher-remplacer en espérant | Renommer un champ signale tous les usages cassés |

Usage central dans ce projet : chaque DTO Java a son **interface TypeScript** jumelle.

```mermaid
flowchart LR
  J["ProfessionalSummaryDto.java<br/>record Java"] -->|sérialisé en JSON par Jackson| JSON["{ id, lastName, firstName,<br/>phone, email, profession, cities }"]
  JSON -->|typé côté front par| T["ProfessionalSummary.ts<br/>interface TypeScript"]
```

```ts
// Forme du JSON renvoyé par GET /api/professionals (exemple prévu à l'étape 8).
export interface ProfessionalSummary {
  id: number;
  lastName: string;
  firstName: string;
  phone: string;
  email: string;
  profession: Profession;
  cities: CitySummary[];
}
```

Une interface n'existe qu'à la compilation : elle ne produit aucun code. Elle ne valide pas le JSON reçu, elle documente sa forme. La validation reste côté back.

Le projet est généré en mode `strict` (`tsconfig.json`) : `null` et `undefined` doivent être traités explicitement.

## 6. SCSS : pourquoi

SCSS est un CSS enrichi, compilé en CSS par la CLI. Tout CSS valide est du SCSS valide : on peut l'adopter progressivement.

| Fonction | CSS | SCSS |
|---|---|---|
| Variables | `--couleur: #005` (variables CSS, à l'exécution) | `$couleur: #005` (à la compilation) + variables CSS |
| Imbrication | Répéter `.card .title`, `.card .phone` | `.card { .title {} .phone {} }` |
| Réutilisation | Copier-coller | `@mixin` / `@include` |
| Découpage | Un `@import` = une requête | `@use` fusionné à la compilation |

Raison décisive ici : le **thème d'Angular Material** se configure en SCSS (`@use '@angular/material' as mat;` dans `styles.scss`), à l'étape 8 ou 9.

### Portée des styles

Par défaut, le style d'un composant **ne s'applique qu'à ce composant** (*view encapsulation* `Emulated`). Angular ajoute un attribut unique aux éléments et aux sélecteurs. Un `.title` dans `search.scss` ne touche pas le `.title` d'un autre composant.

| Fichier | Portée |
|---|---|
| `src/styles.scss` | Toute l'application (thème, polices, mise en page générale) |
| `src/app/**/x.scss` | Le composant `x` seulement |

## 7. Principes de base d'Angular

### Liaisons de données (template ↔ classe)

```mermaid
flowchart LR
  C[Classe .ts] -->|"{{ valeur }} interpolation"| H[Template .html]
  C -->|"[propriété]=valeur"| H
  H -->|"(événement)=méthode()"| C
```

| Syntaxe | Sens | Exemple | Blade |
|---|---|---|---|
| `{{ expr }}` | classe → affichage | `{{ pro.lastName }}` | `{{ $pro->last_name }}` |
| `[prop]="expr"` | classe → propriété HTML | `[disabled]="form.invalid"` | `@disabled(...)` |
| `(event)="f()"` | clic, saisie → classe | `(click)="edit(pro)"` | — (JavaScript à part) |
| `@if (cond) { }` | condition | `@if (results().length === 0) { Aucun résultat }` | `@if` |
| `@for (x of list; track x.id) { }` | boucle | `@for (pro of results(); track pro.id)` | `@foreach` |

`track` indique l'identifiant de chaque élément : Angular ne redessine que les lignes qui changent.

### Signals et mode zoneless

Un *signal* est une variable qui prévient Angular quand sa valeur change. Angular met alors à jour les seuls endroits de l'écran qui l'affichent.

```ts
results = signal<ProfessionalSummary[]>([]);   // création
results();                                      // lecture (appel de fonction)
results.set(data);                              // écriture : l'affichage suit
count = computed(() => this.results().length);  // valeur dérivée, recalculée seule
```

Le projet est généré en **zoneless** : pas de `zone.js`, la bibliothèque historique qui surveillait tout le navigateur pour deviner quand redessiner. Conséquence pratique : une donnée affichée doit être un signal, sinon l'écran ne se met pas à jour.

### Services et injection de dépendances

Un **service** est une classe sans affichage, partagée entre composants : appels HTTP, état commun. Angular la crée une seule fois et la fournit à qui la demande, exactement comme le conteneur de Spring ou de Laravel.

```ts
@Injectable({ providedIn: 'root' })        // une instance pour toute l'application
export class ProfessionalService {
  private readonly http = inject(HttpClient);   // injection
}
```

| Angular | Spring | Laravel |
|---|---|---|
| `@Injectable({ providedIn: 'root' })` | `@Service` | classe enregistrée dans le conteneur |
| `inject(X)` | injection par constructeur (`@RequiredArgsConstructor`) | type-hint dans le constructeur |

```mermaid
flowchart TD
  C1[SearchPage] -->|inject| S[ProfessionalService]
  C2[ProfessionalDialog] -->|inject| S
  S -->|inject| H[HttpClient]
  H -->|HTTP| API[(API Spring)]
```

Règle : le composant affiche et réagit, le service parle à l'API. Même séparation que controller / service côté back.

### Routage

`app.routes.ts` associe une URL à un composant de page. `<router-outlet>` dans `app.html` est l'endroit où la page s'affiche.

```ts
export const routes: Routes = [
  { path: '', component: SearchPage },   // prévu à l'étape 8
];
```

### Composants standalone

Depuis Angular 17, un composant déclare lui-même ce qu'il utilise (`imports: [...]`). Les anciens `NgModule` ne sont plus nécessaires. Les tutoriels antérieurs à 2023 qui parlent de `app.module.ts` décrivent l'ancienne méthode.

### Formulaires réactifs

Le formulaire est décrit dans la classe, le template s'y branche. Ses règles reprennent celles de `ProfessionalRequest` côté back (étape 9) :

```ts
form = new FormGroup({
  lastName: new FormControl('', [Validators.required, Validators.maxLength(255)]),
  email: new FormControl('', [Validators.required, Validators.email]),
});
```

La validation front sert le confort de l'utilisateur. La validation back reste la seule qui fait foi : le front peut être contourné.

## 8. Communication avec l'API

`HttpClient` envoie les requêtes. Il renvoie un **Observable** : un flux qui livre la réponse plus tard. Rien ne part tant que personne ne s'y abonne.

```mermaid
sequenceDiagram
  participant U as Utilisateur
  participant C as SearchPage (composant)
  participant S as ProfessionalService
  participant A as API Spring
  U->>C: choisit "Plombier", clique Rechercher
  C->>S: search({ professionId: 53 })
  S->>A: GET /api/professionals?professionId=53
  A-->>S: 200 [ ProfessionalSummaryDto... ]
  S-->>C: Observable<ProfessionalSummary[]>
  C->>C: results.set(data)
  C-->>U: la liste s'affiche
```

| Notion | Angular | Laravel / PHP |
|---|---|---|
| Client HTTP | `HttpClient` | `Http::get()` |
| Réponse asynchrone | `Observable` (bibliothèque RxJS) | — (PHP attend la réponse) |
| Activation | `provideHttpClient()` dans `app.config.ts` | — |
| Erreur 400 / 409 | callback `error`, lecture du `ProblemDetail` | `$response->json()` |

Les erreurs `ProblemDetail` du back (`errors.email`, `errors.lastName`...) seront affichées sous les champs du formulaire à l'étape 9.

## 9. Structure prévue du code

```
annuaire-front/src/app/
├── core/                  # Une seule instance, sans affichage
│   ├── models/            # Interfaces TypeScript, jumelles des DTO
│   └── services/          # Appels HTTP (ProfessionalService, ReferenceService)
├── features/              # Une fonctionnalité = un dossier
│   ├── search/            # Page de recherche + liste des résultats (étape 8)
│   └── professional-dialog/   # Popup fiche détaillée / ajout (étape 9)
└── shared/                # Composants réutilisables
```

```mermaid
flowchart TD
  F[features/] -->|utilise| SH[shared/]
  F -->|utilise| CO[core/]
  SH -->|utilise| CO
```

`core/` ne dépend de rien d'autre. Comparaison avec le back :

| Front | Back |
|---|---|
| `core/models/` | `dto/` |
| `core/services/` | `service/` + `controller/` vus de l'extérieur |
| `features/` | — (affichage) |

## 10. Outillage : npm et la CLI

| Action | Commande (dans le conteneur) | Laravel |
|---|---|---|
| Lancer le serveur de dev | `docker compose up -d` (lance `ng serve`) | `php artisan serve` |
| Ajouter une dépendance | `npm install <paquet>` | `composer require` |
| Ajouter une bibliothèque Angular avec configuration | `ng add @angular/material` | — |
| Générer un composant | `ng generate component features/search` | `php artisan make:*` |
| Générer un service | `ng generate service core/services/professional` | — |
| Lancer les tests | `ng test` (Vitest) | `php artisan test` |
| Build de production | `ng build` → `dist/` | — |

Les commandes s'exécutent dans le conteneur : `docker compose exec front npx ng generate ...`, comme `./mvnw` côté back.

`ng serve` surveille les fichiers : une sauvegarde dans IntelliJ recompile et recharge la page du navigateur automatiquement.
