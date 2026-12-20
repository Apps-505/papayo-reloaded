# Architecture de Papayoo Reloaded

## Vue d'ensemble

L'application suit l'architecture recommandée par Google (*Guide to app architecture*), comme Click2Play : couche **UI** (Compose + ViewModel), couche **domaine** (modèles et règles), couche **données** (Room). Différence : le domaine est un **module Gradle à part, en Kotlin pur** (voir [ADR 0002](adr/0002-module-domain-kotlin-pur.md)).

```
 ┌─────────── app ────────────┐
 │ Screen ⇄ ViewModel          │   (écrans à venir)
 │ data/repository  (Hilt)     │──► data/db : Room
 └──────────────┬─────────────┘
                │ appelle
                ▼
 ┌────────── domain ──────────┐
 │ model/  Variants, RoundInput│
 │ rules/  RoundScorer         │
 │         GameEngine, Ranking │
 │         PassPlanner, ...    │
 │ stats/  PlayerStats         │
 └────────────────────────────┘
```

Règle de dépendance : `app` → `domain`. `domain` ne dépend de rien (ni Android, ni bibliothèque). Les écrans ne connaîtront que les interfaces `GameRepository` et `PlayerRepository`, ce qui permet de les tester avec des doublures.

## Le moteur de règles (`domain`)

Tout est **sans état** : on fournit les données, on obtient un résultat. La base de données ne stockera que ce qui a été saisi ; scores cumulés, classement et statistiques sont toujours recalculés. Une manche corrigée corrige donc tout le reste.

| Élément | Rôle |
|---|---|
| `DealRules` | Cartes par joueur, cartes de l'écart, retrait des « 1 » à 7 et 8 joueurs |
| `PassPlanner` | Destinataire de l'écart à chaque manche selon la rotation choisie |
| `RoundInput` | Saisie d'une manche : points des plis, Papayoo, Payoo 1, paris |
| `CardTally` | Saisie détaillée : Payoos cochés → points des plis, cartes manquantes ou en double |
| `RoundScorer` | Validation de la saisie et score de la manche (Grand Chelem, Payoo 1 bonus, paris) |
| `GameEngine` | Rejoue les manches : cumul, Score exact, cible atteinte |
| `Ranking` | Classement, ex æquo, gagnants |
| `ValueSummary`, `PlayerStats` | Moyenne, médiane, min, max, écart type, paris, victoires… |

### Points de conception

- **Ordre des joueurs** : la liste suit le sens des aiguilles d'une montre ; le suivant est le voisin de gauche. L'écart se calcule par un décalage de places.
- **Cible par manche** : chaque manche enregistre la cible en vigueur. Reprendre une partie terminée en relevant la cible ne réécrit pas les divisions par deux déjà faites (Score exact).
- **Manches héritées** : une partie dupliquée copie toutes les manches, marquées `inherited`. Elles comptent dans ses scores mais pas dans les statistiques, pour ne pas compter deux fois la même manche.
- **Variantes désactivées** : une partie créée avec l'interrupteur désactivé enregistre `Variants.NONE`. Les dernières variantes utilisées seront mémorisées à part (préférences), pour les proposer à la partie suivante.
- **Arrêt anticipé** : une partie peut être déclarée terminée avant la cible ; le classement est celui du moment (`GameForStats.finished`).

## Données (`app/data`)

### Base Room (`papayoo.db`, voir [ADR 0004](adr/0004-room-2-8.md))

| Table | Rôle | Clés |
|---|---|---|
| `players` | Joueurs connus | `id` auto, `name` unique |
| `games` | Partie : cible, fin (date, arrêt manuel), partie d'origine si copie, variantes (colonnes `variant_*`) | `id` auto |
| `game_players` | Place de chaque joueur (`seat` dans le sens des aiguilles d'une montre) | (`game_id`, `seat`) ; (`game_id`, `player_id`) unique |
| `rounds` | Manche : numéro, cible en vigueur, héritée ou non, Papayoo, Payoo 1 | `id` auto ; (`game_id`, `number`) unique |
| `round_scores` | Points des plis et annonce de chaque joueur | (`round_id`, `player_id`) |
| `last_variants` | Une ligne : derniers réglages de variantes et état de l'interrupteur | `id` = 0 |

- Supprimer une partie supprime ses joueurs placés et ses manches (CASCADE) ; un joueur utilisé dans une partie ne peut pas être supprimé (RESTRICT).
- Les variantes sont stockées en colonnes ; leurs codes texte (`VariantsMapper`) sont figés.
- Opérations à plusieurs étapes (ajout de manche puis fin de partie, duplication…) dans une transaction (`withTransaction`).

### Versions du schéma

| Version | Changement | Migration |
|---|---|---|
| 1 | Schéma initial | — |

### Dépôts

- `PlayerRepository` : liste et ajout (nom nettoyé, non vide, unique sans tenir compte de la casse).
- `GameRepository` : création (mémorise le dernier choix de variantes), ajout, correction et suppression de manche, fin anticipée, reprise (cible relevée si besoin), duplication.

## Faire évoluer l'application

- **Nouvel écran** : `feature/<nom>/` avec `<Nom>Screen.kt` (Route + Screen sans état) et `<Nom>ViewModel.kt`.
- **Schéma Room** : incrémenter `PapayooDatabase.version`, ajouter une migration et son test ; committer le nouveau schéma exporté dans `app/schemas/`.
- **Synchronisation** (plus tard) : nouvelle implémentation des interfaces de dépôts, liée dans `data/di/DataModule.kt`.

## À venir

- Écrans des maquettes et tests d'écran.
- Export/import JSON des données.
