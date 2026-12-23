# 0008 — Dépendances, versions et publication

- Date : 2026-12-21
- Statut : acceptée ; signature des versions de test remplacée par l'ADR 0015, Dependabot par l'ADR 0017, numérotation complétée par l'ADR 0018, publication remplacée par l'ADR 0020

## Décisions

- **Versions centralisées** dans `gradle/libs.versions.toml` (catalogue Gradle).
- **Dependabot** propose chaque semaine les mises à jour Gradle (groupées : AndroidX, Kotlin) et des actions GitHub. Une PR de Dependabot est **fusionnée automatiquement quand la CI est verte** (`dependabot-automerge.yml`) ; une CI rouge la laisse ouverte pour examen.
- **Numérotation** SemVer (`versionName`) ; `versionCode` croissant. Historique dans `CHANGELOG.md` (format Keep a Changelog).
- **Publication** : pousser une étiquette `vX.Y.Z` lance `release.yml`, qui revérifie, compile et crée la Release GitHub avec les APK.
- **Signature** :
  - versions de test : clé de debug fixe committée (`app/debug.keystore`), pour installer une version par-dessus l'autre sans perdre les données ;
  - release : clé secrète fournie par les secrets GitHub (`RELEASE_KEYSTORE_*`). Pas de vraie clé pour l'instant : elle n'est nécessaire que pour Google Play.

## Conséquences

- Sans les secrets, l'APK release n'est pas signé ; l'APK de debug reste joint à chaque Release.
- Une clé de release perdue empêche toute mise à jour sur Google Play : à créer et sauvegarder avant une première publication.
