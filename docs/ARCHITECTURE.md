# Architecture de Papayoo Reloaded

## Vue d'ensemble

L'application suit l'architecture recommandée par Google (*Guide to app architecture*), comme Click2Play : couche **UI** (Compose + ViewModel), couche **domaine** (modèles et règles), couche **données** (Room). Différence : le domaine est un **module Gradle à part, en Kotlin pur** (voir [ADR 0002](adr/0002-module-domain-kotlin-pur.md)).

```
 ┌─────────── app ────────────┐
 │ Screen ⇄ ViewModel          │   (à venir : Hilt, Room, navigation)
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

Règle de dépendance : `app` → `domain`. `domain` ne dépend de rien (ni Android, ni bibliothèque).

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

## À venir

- Couche données : Room (joueurs, parties, manches), schémas exportés et migrations testées, sauvegarde automatique Android et export/import JSON.
- Injection de dépendances : Hilt.
- Écrans des maquettes, un paquet par écran (`feature/<nom>/`), tests d'écran.
- Tests instrumentés sur émulateur dans la CI, dès les premiers tests Room.
