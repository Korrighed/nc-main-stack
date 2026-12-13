# Aide-mémoire des commandes

Complété par l'agent `formateur` après chaque commande utilisée en séance.
Format : commande · effet · équivalent Laravel · annulation.

## WSL / système

- `wsl -l -v` (PowerShell) · liste les distributions WSL, leur état et leur version (1 ou 2) · aucun · aucune
- `echo $WSL_DISTRO_NAME` · affiche le nom de la distribution WSL courante · aucun · aucune
- `sudo apt install openjdk-25-jdk-headless` · installe le JDK 25 sans interface graphique, pour l'analyse de code d'IntelliJ · aucun · `sudo apt remove openjdk-25-jdk-headless`

## Docker / PostgreSQL

- `cp .env.example .env` · crée la config locale à partir du modèle versionné · identique en Laravel · supprimer `.env`
- `docker compose up -d` · télécharge l'image si absente, crée réseau + volume + conteneur, démarre en arrière-plan · `./vendor/bin/sail up -d` · `docker compose down` (garde le volume)
- `docker compose pull` · retélécharge l'image du tag (ex. correctif `18.x`) ; suivi de `up -d` pour recréer le conteneur · `sail pull` · aucune
- `docker compose exec db sh -c 'psql -U "$POSTGRES_USER" -d "$POSTGRES_DB" -c "<SQL>"'` · exécute une requête SQL dans le conteneur ; les variables sont résolues par le `sh` du conteneur, injectées par compose depuis `.env` · `sail psql` · aucune
- `docker compose exec api ./mvnw compile` · compile le Java et copie les ressources dans `target/classes` ; DevTools redémarre l'app, Flyway et Hibernate s'exécutent au redémarrage · `composer dump-autoload` (approximatif) · aucune
- `docker compose exec db sh -c 'psql ... -c "\dt"'` · liste les tables du schéma · `php artisan db:show` · aucune
- `docker rm -f <conteneur>` · arrête et supprime un conteneur · aucun · aucune (recréer via `docker compose up -d`)
- `docker volume rm <volume>` · supprime un volume et ses données · aucun · aucune, données perdues
- `docker version` · affiche client + serveur Docker (Docker Desktop ou non) · aucun · aucune

## Maven / Spring Boot

- `curl -fsS https://start.spring.io/starter.tgz -d type=maven-project -d bootVersion=... -d javaVersion=25 -d groupId=... -d artifactId=... -d packageName=... -d baseDir=<dossier> -d dependencies=<liste> | tar -xzvf - --skip-old-files --warning=no-unknown-keyword` · génère le squelette Spring Boot (pom.xml, mvnw, src/) sans Java local · `composer create-project laravel/laravel` · supprimer les fichiers générés
- `docker compose logs -f api` · suit les logs du service ; `Ctrl+C` quitte sans arrêter · `sail logs -f` · aucune
- `docker compose logs api | grep -E "DbMigrate|Started|WARN|ERROR"` · ne garde que migrations, démarrage et problèmes · `tail -f storage/logs/laravel.log | grep` · aucune
- `docker compose exec api javap -p target/classes/<chemin>.class` · liste champs et méthodes d'une classe compilée (voir ce que Lombok a généré) · aucun · aucune
- `{ echo 'BEGIN;'; cat <migration>.sql; echo '<SELECT de contrôle>'; echo 'ROLLBACK;'; } | docker compose exec -T db sh -c 'psql -U "$POSTGRES_USER" -d "$POSTGRES_DB"'` · teste une migration sans rien laisser en base (DDL transactionnel PostgreSQL) · impossible en MySQL · aucune
- `docker compose exec api ./mvnw dependency:tree` · arbre des dépendances : quel starter apporte quelle bibliothèque · `composer show --tree` · aucune

## Angular CLI

- `docker run --rm -it --user node -e NG_CLI_ANALYTICS=false -v "$PWD/annuaire-front":/app -w /app node:26-slim npx -y @angular/cli@22 new annuaire-front --directory . --style scss --routing --no-ssr --zoneless --skip-git --ai-config=none --package-manager npm --interactive=false` · génère le workspace Angular dans un conteneur jetable, sans Node local · `composer create-project laravel/laravel` · vider `annuaire-front/`
- `docker run --rm node:26-slim npx -y @angular/cli@22 new --help` · liste les options de `ng new` pour la version visée · `laravel new --help` · aucune
- `docker compose up -d` puis `docker compose logs -f front` (depuis `annuaire-front/`) · lance `ng serve` sur `localhost:4200` · `php artisan serve` · `docker compose down`
- `docker compose run --rm front npm ci` · installe `node_modules/` exactement selon `package-lock.json` (après un clone) · `composer install` · supprimer `node_modules/`

## IntelliJ (actions de génération)

- `Alt+0` · fenêtre *Commit* : fichiers modifiés non commités · vue *Source Control* de VS Code · aucune
- `Alt+9` · fenêtre *Git*, onglet *Log* : graphe des branches · extension *Git Graph* · aucune
- `Ctrl+D` (sur un fichier de *Commit*) · diff côte à côte · diff de VS Code · aucune

## Git

- `git config --global user.name "<nom>"` / `user.email "<email>"` · identité utilisée dans les commits · identique · relancer avec l'ancienne valeur
- `git config core.filemode true` · fait suivre le bit exécutable par git (nécessaire pour `mvnw` sous Linux) · identique · `git config core.filemode false`
- `git switch -c feature/<nom>` · crée la branche depuis la branche courante et bascule dessus · aucun · `git switch dev` puis `git branch -d feature/<nom>`
- `git branch -m <nouveau-nom>` · renomme la branche courante · aucun · `git branch -m <ancien-nom>`
