# 0009 — Début de manche enregistré en base

- Date : 2026-12-21
- Statut : acceptée

## Contexte

Entre le début de manche (couleur du Papayoo, paris) et la fin de manche, il peut se passer plusieurs minutes : l'application peut être fermée par le système ou par erreur.

## Décision

La saisie du début de manche est enregistrée dans la base à chaque modification (`games.draft_papayoo_suit`, table `draft_bets`), et effacée quand la manche est validée. La saisie de fin de manche, elle, reste en mémoire (ViewModel).

## Conséquences

- Rien n'est perdu si l'application est fermée pendant une manche ; le début de manche se retrouve aussi après un redémarrage du téléphone.
- Une partie dupliquée ne reprend pas le début de manche en cours de l'originale.
