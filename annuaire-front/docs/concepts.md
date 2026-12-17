# Front — concepts

Notions d'Angular, TypeScript et SCSS, avec l'équivalent Laravel. Où elles apparaissent dans le code : [code.md](code.md).

Versions : Angular 22, TypeScript 6, Node 26 (dans Docker), Vitest.

## Sommaire

1. [SPA : qui parle à qui](#1-spa--qui-parle-à-qui)
2. [Composant](#2-composant)
3. [TypeScript](#3-typescript)
4. [SCSS](#4-scss)
5. [Template et liaisons](#5-template-et-liaisons)
6. [Signals et mode zoneless](#6-signals-et-mode-zoneless)
7. [Services, injection, routage](#7-services-injection-routage)
8. [Formulaires réactifs](#8-formulaires-réactifs)
9. [Appels HTTP](#9-appels-http)

## 1. SPA : qui parle à qui

*SPA* (*Single Page Application*) : une seule page HTML, dont le contenu est piloté par JavaScript.

```mermaid
flowchart LR
  NG["ng serve (port 4200)"] -->|1. livre l'application| A[Navigateur : Angular]
  A -->|2. requêtes HTTP JSON| API["API Spring (port 8080)"]
  API -->|3. JSON| A
```

`ng serve` ne fait que livrer l'application. Ensuite, c'est le navigateur qui appelle l'API.

| Laravel (Blade) | SPA |
|---|---|
| Le serveur construit le HTML avec les données, page par page | Le serveur livre une page vide, Angular la remplit |
| Un clic = une nouvelle page chargée | Un clic = JavaScript change l'affichage, sans recharger |

**CORS** (*Cross-Origin Resource Sharing*) — Page sur `localhost:4200`, API sur `localhost:8080` : origines différentes. Le navigateur bloque la réponse si l'API ne l'autorise pas par l'en-tête `Access-Control-Allow-Origin`. Configuré côté Spring. Laravel : `config/cors.php`.

## 2. Composant

Brique de base : un morceau d'écran avec son comportement. Trois fichiers, trois langages.

```mermaid
flowchart LR
  TS[".ts : classe<br/>données et actions"] <-->|liaisons| H[".html : template<br/>structure affichée"]
  S[".scss : style<br/>limité au composant"] --> H
```

```ts
@Component({
  selector: 'app-root',        // balise HTML qui affiche ce composant
  templateUrl: './app.html',
  styleUrl: './app.scss',
  imports: [RouterOutlet],     // composants utilisés dans le template
})
export class App { ... }
```

| Fichier | Contient | Laravel |
|---|---|---|
| `.ts` | Données, méthodes appelées par les clics | Logique du controller pour la vue |
| `.html` | HTML + syntaxe Angular | Vue Blade |
| `.scss` | Style de ce composant seulement | — |
| `.spec.ts` | Test | Test Feature |

**Standalone** — Depuis Angular 17, un composant déclare lui-même ses dépendances (`imports`). Les `NgModule` (`app.module.ts`) des anciens tutoriels ne sont plus nécessaires.

## 3. TypeScript

JavaScript + types, compilé en JavaScript par la CLI (comme Maven compile Java).

| Sans types | Avec types |
|---|---|
| `pro.lastNme` : `undefined` à l'exécution | Erreur de compilation, soulignée dans l'IDE |
| On devine la forme du JSON | Une interface la décrit, l'autocomplétion suit |
| Renommer = chercher-remplacer | Renommer signale tous les usages cassés |

**Interface** — Décrit la forme d'un objet. Chaque DTO Java aura son interface jumelle :

```mermaid
flowchart LR
  J["ProfessionalSummaryDto.java"] -->|Jackson : JSON| JSON["{ id, lastName, ... }"] -->|typé par| T["interface ProfessionalSummary"]
```

Une interface n'existe qu'à la compilation : elle documente le JSON, elle ne le valide pas.
Mode `strict` (`tsconfig.json`) : `null` et `undefined` doivent être traités explicitement.

## 4. SCSS

CSS enrichi, compilé en CSS. Tout CSS valide est du SCSS valide.

| Fonction | CSS | SCSS |
|---|---|---|
| Variables | `--couleur` (à l'exécution) | `$couleur` (à la compilation) |
| Imbrication | `.card .title`, `.card .phone` | `.card { .title {} .phone {} }` |
| Réutilisation | Copier-coller | `@mixin` / `@include` |
| Découpage | `@import` = une requête | `@use`, fusionné à la compilation |

Raison décisive ici : le thème d'Angular Material se configure en SCSS.

**Portée** — Par défaut (*view encapsulation* `Emulated`), le style d'un composant ne touche que ce composant. `src/styles.scss` s'applique à toute l'application.

## 5. Template et liaisons

```mermaid
flowchart LR
  C[Classe .ts] -->|"{{ valeur }}, [propriété]"| H[Template .html]
  H -->|"(événement)"| C
```

| Syntaxe | Sens | Exemple | Blade |
|---|---|---|---|
| `{{ expr }}` | Classe → affichage | `{{ pro.lastName }}` | `{{ $pro->last_name }}` |
| `[prop]="expr"` | Classe → propriété HTML | `[disabled]="form.invalid"` | `@disabled(...)` |
| `(event)="f()"` | Clic, saisie → classe | `(click)="edit(pro)"` | — |
| `@if (cond) { }` | Condition | `@if (results().length === 0) { ... }` | `@if` |
| `@for (x of list; track x.id) { }` | Boucle | `@for (pro of results(); track pro.id)` | `@foreach` |

`track` : identifiant de chaque élément, Angular ne redessine que les lignes qui changent.

## 6. Signals et mode zoneless

*Signal* : variable qui prévient Angular quand sa valeur change. Seuls les endroits qui l'affichent sont redessinés.

```ts
results = signal<ProfessionalSummary[]>([]);   // création
results();                                      // lecture
results.set(data);                              // écriture : l'affichage suit
count = computed(() => this.results().length);  // valeur dérivée
```

*Zoneless* : sans `zone.js`, la bibliothèque historique qui surveillait tout le navigateur pour deviner quand redessiner. Conséquence : une donnée affichée doit être un signal.

## 7. Services, injection, routage

**Service** — Classe sans affichage, partagée : appels HTTP, état commun. Une seule instance, injectée à qui la demande.

```ts
@Injectable({ providedIn: 'root' })
export class ProfessionalService {
  private readonly http = inject(HttpClient);
}
```

| Angular | Spring | Laravel |
|---|---|---|
| `@Injectable({ providedIn: 'root' })` | `@Service` | Classe du conteneur |
| `inject(X)` | Injection par constructeur | Type-hint dans le constructeur |

Règle : le composant affiche et réagit, le service parle à l'API.

**Routage** — `app.routes.ts` associe une URL à un composant ; `<router-outlet>` est l'emplacement où il s'affiche. Laravel : `routes/web.php` + `@yield('content')`.

## 8. Formulaires réactifs

Le formulaire est décrit dans la classe, le template s'y branche :

```ts
form = new FormGroup({
  lastName: new FormControl('', [Validators.required, Validators.maxLength(255)]),
  email: new FormControl('', [Validators.required, Validators.email]),
});
```

La validation front sert le confort. Seule la validation back fait foi : le front peut être contourné.

## 9. Appels HTTP

`HttpClient` renvoie un **Observable** (bibliothèque RxJS) : un flux qui livrera la réponse plus tard. Rien ne part tant que personne ne s'y abonne.

```mermaid
sequenceDiagram
  participant U as Utilisateur
  participant C as Composant
  participant S as Service
  participant A as API
  U->>C: clique Rechercher
  C->>S: search(filtres)
  S->>A: GET /api/professionals?...
  A-->>S: 200 JSON
  S-->>C: Observable
  C->>C: results.set(data)
  C-->>U: la liste s'affiche
```

| Notion | Angular | Laravel / PHP |
|---|---|---|
| Client HTTP | `HttpClient` | `Http::get()` |
| Réponse asynchrone | `Observable` | — (PHP attend) |
| Activation | `provideHttpClient()` dans `app.config.ts` | — |
| Erreur 400 / 409 | Callback `error`, lecture du `ProblemDetail` | `$response->json()` |
