# 0007 — Qualité du code et stratégie de tests

- Date : 2026-12-21
- Statut : acceptée ; étapes lancées sur une PR précisées par l'ADR 0022

## Contexte

L'application est développée depuis un téléphone, sans Android Studio : la CI est le seul endroit où le code est compilé, analysé et testé. Elle doit donc tout vérifier.

## Décision

Chaque push et chaque PR passent par le workflow « Android CI » :

| Étape | Outil | Bloquant si |
|---|---|---|
| Style | ktlint (style `android_studio`, moteur 1.8.0 figé) | écart de mise en forme |
| Analyse statique | detekt 1.23.8, règles dans `config/detekt/detekt.yml` | complexité, taille, nommage… |
| Schéma de base | comparaison de `shared/schemas/` avec le schéma généré | schéma modifié non committé |
| Tests unitaires | JUnit sur la JVM : domaine, mappers d'écran, ViewModels | un test échoue |
| Tests d'écran | Roborazzi (voir ADR 0005) | une capture diffère de sa référence |
| Couverture | Kover sur le module `domain` | moins de 90 % |
| Lint Android | `lintDebug` | une erreur |
| Build release | R8 (minification) | échec de compilation |
| Tests instrumentés | émulateur API 31 (minSdk) : dépôts Room, migrations | un test échoue |

Répartition des tests :
- **règles du jeu** : tests unitaires du domaine, les plus nombreux ;
- **logique d'écran** (mappers, saisie, ViewModels) : tests JVM avec dépôts factices ;
- **apparence** : captures Roborazzi ;
- **base de données** (requêtes, transactions, migrations) : tests instrumentés, seule façon de tester le vrai SQLite.

## Conséquences

- Les versions des outils d'analyse sont figées : un même code donne le même verdict d'une semaine à l'autre ; Dependabot propose les mises à jour.
- detekt embarque son propre compilateur Kotlin : la version de Kotlin de sa configuration est forcée sur celle avec laquelle il a été compilé (`build.gradle.kts` racine, `detektKotlin` dans `libs.versions.toml`).
- Une capture de référence se met à jour volontairement (workflow « Screenshot references »), jamais automatiquement. Le même workflow committe le schéma Room d'une nouvelle version de la base, et échoue si un schéma déjà publié a changé.
