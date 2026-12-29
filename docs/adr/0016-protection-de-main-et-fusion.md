# 0016. Protection de `main`, fusion en squash et titre des PR

- Statut : Acceptée ; fusion par le propriétaire et étiquette `v1` remplacées par l'ADR 0019, types de commit complétés par l'ADR 0021, contrôle exigé `deploy` remplacé par `web` (ADR 0031)
- Date : 2026-12-22

## Contexte

Le propriétaire travaille seul et ne modifie pas le code : les évolutions arrivent par des pull requests ouvertes par des agents. Rien n'empêchait jusqu'ici de pousser directement sur `main`, de fusionner une PR dont la CI était rouge, ni de choisir un autre mode de fusion. Ces règles sont communes aux repos d'Apps-505 (`RULES.md` du repo `standards`, § 8).

## Décision

- **Ruleset sur `main`** : PR obligatoire, checks exigés `build`, `instrumented` (Android CI), `deploy` (Web) et `PR / Titre de la PR` ; pas de force-push ni de suppression.
  - Aucune approbation exigée ; la branche n'a pas à être à jour avec `main` avant la fusion.
  - Les administrateurs peuvent contourner la règle **uniquement depuis une PR** : fusionner une PR dont la CI est rouge reste possible, pousser directement sur `main` non.
- **Fusion en squash uniquement** : une PR = un commit sur `main`, avec le titre de la PR comme titre et sa description comme message. Branche supprimée après la fusion.
- **Titre des PR au format Conventional Commits** : `type(portée)!: description`, types `feat`, `fix`, `docs`, `refactor`, `test`, `ci`, `build`, `chore`, portée et `!` facultatifs. Vérifié par le workflow réutilisable `titre-pr.yml` du repo `standards`, appelé à l'étiquette `v1` (`.github/workflows/titre-pr.yml`).

## Conséquences

- L'historique de `main` ne contient que des commits de squash au titre normalisé.
- Une CI cassée sur `main` (outil externe indisponible, par exemple) bloque les fusions ; l'administrateur peut alors fusionner la PR de correction en contournant la règle.
- Un commit poussé par le jeton intégré de GitHub (workflow « Screenshot references ») ne relance pas la CI : les checks exigés manquent alors sur le dernier commit de la PR.
- Les réglages (ruleset, modes de fusion) se font dans les paramètres du repo GitHub, hors du code.
