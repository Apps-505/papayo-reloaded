# 0018. Numéro de version calculé par la CI

- Statut : Acceptée ; complétée par l'ADR 0020
- Date : 2026-12-22

## Contexte

Complète le point « Numérotation » de l'ADR 0008. Le `versionCode` valait 1 en dur : Android n'installe une version par-dessus une autre que si son `versionCode` est supérieur ou égal, et Google Play exige qu'il augmente à chaque publication. Le `versionName` venait seulement de la propriété `papayoo.version` de `gradle.properties`, à modifier à la main avant chaque release. click2play calcule déjà son `versionCode` dans la CI ; la règle est commune aux repos d'Apps-505 (`RULES.md` du repo `standards`, § 10).

## Décision

- **`versionCode` = nombre de commits** de la branche compilée (`git rev-list --count HEAD`), calculé par la CI (`android.yml`, `release.yml`, avec `fetch-depth: 0`) et passé à Gradle par `-Ppapayoo.versionCode`. En compilation locale, sans cette propriété : 1.
- **`versionName` = étiquette `vX.Y.Z`** à la release : `release.yml` (APK) et `web.yml` (« À propos » de la version de production) passent `-Ppapayoo.version` sans le « v ».
- Entre deux releases, `versionName` reste la valeur de `papayoo.version` dans `gradle.properties`, tenue à la main.

## Conséquences

- Le premier APK construit ainsi a un `versionCode` supérieur à 50, au-dessus du 1 des versions déjà installées : elles se mettent à jour par-dessus, sans perte de données.
- Chaque fusion dans `main` (squash) ajoute un commit, donc augmente le `versionCode`. `main` étant protégée contre le force-push (ADR 0016), il ne redescend jamais.
- Une compilation locale (`versionCode` 1) ne s'installe pas par-dessus une version de la CI ; elle ne sert qu'à tester.
- Les APK de PR comptent les commits du commit de fusion temporaire de GitHub : leur `versionCode` n'a pas de sens au-delà du test.
- La version affichée entre deux releases peut être en retard sur la dernière étiquette si `gradle.properties` n'a pas été mis à jour.
