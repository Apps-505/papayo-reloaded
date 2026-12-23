# 0022. CI allégée sur les PR

- Statut : Acceptée (script remplacé par une action partagée : ADR 0023)
- Date : 2026-12-23

## Contexte

Complète l'ADR 0007 : chaque PR passait par toute la CI, même pour une correction de documentation. Les tests sur émulateur tournaient aussi pour un simple changement d'écran. Le propriétaire a demandé le 2026-12-23 d'alléger ces deux cas.

Un filtre `paths` sur le workflow ne convient pas : un check exigé qui ne se lance pas reste en attente et bloque la PR. Un job sauté par une condition compte, lui, comme réussi.

## Décision

- Un job `portee`, dans « Android CI » et « Web », classe les fichiers modifiés de la PR avec `.github/scripts/portee-ci.sh` :
  - **documentation seule** : `build`, `instrumented` et `deploy` sont sautés ;
  - **rien qui touche la base** (écrans, textes, version web, tests JVM) : `instrumented` est sauté.
- **Dans le doute, on teste** : le script liste ce qui est sans effet ; tout autre fichier lance les tests. Les règles du jeu (`domain`), le tirage des icônes (`ui/icons`) et les dépendances comptent comme touchant la base.
- **Sur `main`, à la publication et à la demande, tout est vérifié**, documentation comprise : l'APK de test reste disponible à chaque passage.
- Les jobs ne sont sautés que sur une réponse « false » explicite : si `portee` échoue, ils tournent.

## Conséquences

- Noms des checks inchangés : le ruleset n'est pas à modifier.
- Une PR de documentation seule n'a pas d'aperçu web.
- Une erreur de classement ne se verrait qu'après la fusion, sur `main`. Un nouveau dossier est testé d'office ; une dépendance nouvelle des tests instrumentés vers un chemin de la liste oblige à l'en retirer.
- `portee-ci-test.sh` vérifie le classement à chaque passage de la CI.
