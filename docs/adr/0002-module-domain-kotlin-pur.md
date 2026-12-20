# 0002 — Règles du jeu dans un module Kotlin pur

- Date : 2026-12-20
- Statut : acceptée

## Contexte

Les règles combinent plusieurs variantes (Grand Chelem, Payoo 1, paris, Score exact, cible relevée, parties dupliquées). C'est là que les erreurs sont les plus probables et les plus visibles.

## Décision

Les règles et les statistiques vivent dans un module Gradle `domain`, en Kotlin JVM pur, sans dépendance Android ni bibliothèque. Les fonctions sont sans état : on rejoue les manches saisies pour obtenir scores, classement et statistiques.

## Conséquences

- Tests unitaires rapides, sans émulateur ; couverture vérifiée par Kover (90 % minimum).
- L'interface ne fait aucun calcul de score : elle affiche ce que renvoie le domaine.
- Le module peut devenir multiplateforme plus tard (voir ADR 0001).
