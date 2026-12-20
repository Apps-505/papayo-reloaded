# 0001 — Android natif, Kotlin et Compose

- Date : 2026-12-20
- Statut : acceptée

## Contexte

Application pour compter les points en soirée, sur téléphone. Options étudiées : web app installable (PWA), Kotlin Multiplatform, Android natif.

## Décision

Android natif en Kotlin, interface Jetpack Compose et Material 3, Android 12 (API 31) minimum. Mêmes outils et conventions que Click2Play ; compilation par GitHub Actions.

## Conséquences

- Données sur le téléphone, protégées par la sauvegarde automatique Android ; un export/import est prévu.
- Pas de version iPhone. Si elle devient nécessaire, le module `domain` (Kotlin pur) pourra passer en Kotlin Multiplatform sans réécriture des règles.
