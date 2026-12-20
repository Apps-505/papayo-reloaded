# Changelog

Toutes les évolutions notables du projet. Format : [Keep a Changelog](https://keepachangelog.com/fr/1.1.0/), versions : [SemVer](https://semver.org/lang/fr/).

## [Non publié]

### Ajouté

- Base de données Room (joueurs, parties, places, manches, scores, derniers réglages de variantes) et dépôts `PlayerRepository` et `GameRepository` : création, manches, correction, fin anticipée, reprise avec cible relevée, duplication.
- Règles de fin et de reprise de partie dans le domaine (`GameLifecycle`), choix de variantes mémorisé (`VariantChoice`).
- Option « manche sans écart » pour la rotation gauche ↔ droite.
- Injection de dépendances avec Hilt.
- Fusion automatique des PR de Dependabot quand la CI est verte.
- Tests instrumentés (Room) lancés sur émulateur Android 12 dans la CI ; tests unitaires des conversions base ↔ domaine.

### Modifié

- Identifiant de l'application : `com.leclaude.papayooreloaded`.
- Outils : Android Gradle Plugin 9.5, Gradle 9.9, Kotlin 2.5, compilation contre l'API 37.1, ktlint 1.8 fixé.
- Dépendances mises à jour (Dependabot).

## [0.1.0] - 2026-12-20

### Ajouté

- Module `domain` en Kotlin pur : distribution, rotation de l'écart, saisie rapide et détaillée, score d'une manche avec les variantes (Grand Chelem, Payoo 1 bonus, Pari, Score exact), déroulement d'une partie (cible relevée, manches héritées), classement avec ex æquo, statistiques par joueur.
- Tests unitaires du moteur de règles et couverture Kover (90 % minimum).
- Application Android minimale (écran provisoire), icône, thème.
- CI GitHub Actions : ktlint, detekt, build debug et release, tests, couverture, lint Android. Workflow de Release sur étiquette.
- Dependabot, modèles d'issues et de pull request.
- Documentation : README, architecture, ADR, guide d'utilisation.

[Non publié]: https://github.com/aurelien-moret/papayo-reloaded/compare/v0.1.0...HEAD
[0.1.0]: https://github.com/aurelien-moret/papayo-reloaded/releases/tag/v0.1.0
