# 0012 — Modifier les paramètres d'une partie en cours

- Date : 2026-12-21
- Statut : acceptée

## Contexte

Les paramètres d'une partie (joueurs, ordre, variantes, donneur, cible) étaient fixés à sa création. Il faut pouvoir les changer en cours de partie (règles dans `REGLES.md`, « Modifier une partie en cours »), sans réécrire les manches déjà jouées.

## Décision

- **Domaine** : une partie garde ses paramètres de création et une liste de `SetupChange`, chacun valable à partir d'une manche (`beforeRound`) : joueurs présents, variantes, donneur de cette manche, sens, scores d'arrivée, cible avant et après. `GameEngine` rejoue les manches en appliquant les changements : chaque manche a ses `RoundRules` (joueurs, variantes, donneur, rang dans le cycle d'écart), utilisées pour la saisie, la correction et la validation.
- **Modification** (`GameEditing`) : toujours calculée depuis l'état d'avant le changement prévu pour la prochaine manche (« base ») ; elle le remplace, ou le supprime si elle ne change rien. Le début de manche est gardé si seules les variantes ou la cible changent.
- **Base** : version 4, tables `setup_changes` et `setup_change_players` (migration automatique, testée). Les manches ne stockent pas leurs règles : elles se déduisent des changements.
- **Sauvegarde** : format version 2 (`changes` par partie). Une appli plus ancienne refuse un fichier version 2 au lieu d'ignorer les changements, ce qui fausserait les scores. Les fichiers version 1 restent importables (fichiers de référence v1 et v2, `BackupCompatibilityTest`).

## Conséquences

- Les écrans utilisent les joueurs de toute la partie (`allPlayers`, ordre d'arrivée) pour les couleurs et les colonnes ; un joueur absent d'une manche y a « – », et sa courbe est interrompue.
- Le classement et la fin de partie ne portent que sur les joueurs présents.
- Supprimer la dernière manche supprime un changement prévu après elle.
