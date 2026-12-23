# 0020. Publication par une Release GitHub

- Statut : Acceptée
- Date : 2026-12-23

## Contexte

Complète l'ADR 0018. Une version se publiait en poussant une étiquette `vX.Y.Z` : `release.yml` créait la Release GitHub avec les APK, et `web.yml` mettait la version web en production. Le propriétaire travaille depuis un téléphone, où l'interface de GitHub ne permet pas de créer une étiquette seule, mais permet de publier une Release (qui crée l'étiquette). click2play publiait déjà ainsi. Le propriétaire a décidé le 2026-12-23 une release commune aux applis d'Apps-505 (`RULES.md` du repo `standards`, § 10).

## Décision

- **La publication d'une Release GitHub** déclenche `release.yml`, qui appelle le workflow commun `release-android.yml` du repo `standards`, et la mise en production de la version web (`web.yml`). Une étiquette poussée seule ne déclenche plus rien.
- Le workflow refuse une étiquette qui n'a pas la forme `vX.Y.Z` et un CHANGELOG sans section `## [X.Y.Z]`, lance les vérifications (ktlint, detekt, tests, tests d'écran, lint), puis joint `papayoo-reloaded-X.Y.Z.apk` (clé de test) et, si la clé de publication existe, `papayoo-reloaded-X.Y.Z-release.apk`.
- Les notes de version sont écrites par GitHub (bouton *Generate release notes*) ; le workflow n'y touche pas, sauf pour signaler un échec en tête de la description.
- Une **pré-version** reçoit les APK, mais la version web n'est pas mise en production.

## Conséquences

- Une version se publie entièrement depuis un téléphone, après la PR de préparation (CHANGELOG et `gradle.properties`).
- L'APK release non signé n'est plus joint : il ne s'installait pas.
- Une modification du workflow commun touche click2play et papayo-reloaded à la fois ; une PR qui modifie `release.yml` lance un essai à blanc.
