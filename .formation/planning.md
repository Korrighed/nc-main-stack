# Planning — semaine du 2026-12-08

Échéance : vendredi 2026-12-11 au soir. Marge : week-end. Résultats de licence et rendez-vous recruteur vers le 2026-12-15.
Mis à jour chaque soir dans le journal du jour.

## Charge restante (au 2026-12-08 midi)

| Bloc | Étapes | Charge estimée |
|---|---|---|
| Socle (Docker, Spring, modèle, migrations, entités) | 0 à 4 | Fait (1,5 jour) |
| Back : API | 5, 6 | 2 demi-journées |
| Front Angular | 7, 8, 9 | 3 demi-journées |
| Livraison | 10 | 1 demi-journée |
| Bonus : comptes et authentification (Spring Security, `V7`) | hors plan | 2 demi-journées, hors délai sauf marge |

Disponible jusqu'à vendredi soir : 7 demi-journées. Marge : 1 demi-journée.

## Diagramme

```mermaid
gantt
  title Annuaire — fin de la semaine
  dateFormat YYYY-MM-DD HH:mm
  axisFormat %a %d %Hh
  section Back
  5 Repositories + GET recherche      :s5, 2026-12-08 13:00, 4h
  6 POST/PUT + validation + erreurs   :s6, 2026-12-09 08:00, 4h
  section Front
  7 Générer Angular (Docker)          :s7, 2026-12-09 13:00, 2h
  8 Page de recherche + CORS          :s8, after s7, 6h
  9 Popup modification + Ajouter      :s9, 2026-12-10 13:00, 8h
  section Livraison
  10 README, nettoyage, release main  :s10, 2026-12-11 13:00, 4h
  Marge / bonus auth                  :2026-12-12 08:00, 1d
```

## Points d'arrêt du soir

| Soir | Point de contrôle |
|---|---|
| Mardi 8 | `GET /api/professionals?province=SUD` renvoie le JSON attendu (client HTTP IntelliJ). Objectif étendu : back complet (étape 6) |
| Mercredi 9 | Back complet : création et modification persistées, erreur 400 propre sur email invalide. `ng serve` affiche la page |
| Jeudi 10 | Recherche affichant les vraies fiches depuis l'API. Popup de modification commencée |
| Vendredi 11 | Ajout et modification fonctionnels, README de livraison, `release/*` mergée dans `main`, push |

Point non atteint un soir : on prend sur la marge, on ne saute pas d'étape.
