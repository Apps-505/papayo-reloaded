# Papayoo Reloaded

Application Android pour **compter les points au Papayoo**, avec les variantes de la maison, des graphes de progression, des statistiques par joueur et l'historique des parties.

> **En stand-by depuis le 2026-12-26**, au profit d'une autre application. L'appli reste utilisable, mais elle n'évolue plus et ses dépendances ne sont plus mises à jour chaque semaine.

> État actuel : toutes les fonctionnalités ci-dessous sont en place, sur Android et en version web (https://main.papayoo-reloaded.pages.dev, version de test). La version web fonctionne hors ligne et s'installe sur l'écran d'accueil (Android, iPhone).

## Fonctionnalités

- Création de partie : joueurs déjà connus proposés, placés autour de la table ; score cible ; variantes activables d'un seul interrupteur (les dernières variantes utilisées sont reprises).
- Variantes : Grand Chelem, Payoo 1 bonus, Pari, Écart tournant (gauche ↔ droite ou rotation progressive), Score exact. Détail des règles : [docs/REGLES.md](docs/REGLES.md).
- Début de manche : à qui chacun donne son écart et combien de cartes, couleur du Papayoo, paris.
- Fin de manche : saisie rapide (total par joueur) ou détaillée (Payoos cochés), vérification du total de 250.
- Partie : classement, graphe de progression (détail d'un joueur au toucher), correction d'une manche, arrêt anticipé, modification en cours de partie (joueurs, variantes, donneur, cible).
- Historique : recherche, filtre, reprendre une partie (même terminée, en relevant la cible), la dupliquer ou la supprimer.
- Sauvegarde : export et import JSON (anciennes sauvegardes toujours importables), rappel.
- Statistiques par joueur, sur la partie en cours ou sur toutes les parties.
- Icônes des joueurs (animaux, plantes, objets), tirées au hasard et modifiables.
- Plus tard : saisie par photo des plis (V2), synchronisation entre téléphones.

## Prérequis

| Outil | Version |
|---|---|
| Android Studio | Ladybug (2024.2) ou plus récent |
| JDK | 17 (fourni par Android Studio) |
| Appareil / émulateur | Android 12 (API 31) minimum |

## Démarrer

1. Ouvrir le dossier dans Android Studio et laisser la synchronisation Gradle se terminer.
2. Lancer la configuration **app** sur un appareil ou un émulateur.

Sans ordinateur : chaque push sur `main` produit un APK de debug, téléchargeable dans l'onglet **Actions** de GitHub (artefact `papayoo-reloaded-debug-apk`), et chaque version publiée est jointe à sa **Release**.

En ligne de commande :

```bash
./gradlew assembleDebug                      # APK de debug : app/build/outputs/apk/debug/
./gradlew :domain:allTests :app:testDebugUnitTest  # tests unitaires (JVM et navigateur pour les règles)
./gradlew :domain:koverHtmlReport            # couverture : domain/build/reports/kover/html/
./gradlew ktlintCheck detekt                 # style et analyse statique
./gradlew ktlintFormat                       # corrige le style automatiquement
./gradlew lintDebug                          # lint Android
CI=true ./gradlew assembleDebug              # comme la CI : les avertissements du compilateur sont bloquants
./gradlew connectedDebugAndroidTest          # tests instrumentés (appareil ou émulateur)
./gradlew :app:verifyRoborazziDebug          # tests d'écran (comparaison aux références)
./gradlew :app:recordRoborazziDebug          # tests d'écran (nouvelles références)
./gradlew :web:wasmJsBrowserDevelopmentRun   # version web en local (http://localhost:8080)
./gradlew :web:wasmJsBrowserDistribution     # version web : web/build/dist/wasmJs/productionExecutable/
```

## Organisation du code

```
domain/   Kotlin Multiplatform (JVM + WebAssembly) : modèles, règles du jeu, statistiques
  model/    Joueur, variantes, saisie d'une manche
  rules/    Distribution, écart, score d'une manche, déroulement d'une partie, classement
  stats/    Résumés statistiques, statistiques d'un joueur
shared/   Kotlin Multiplatform (Android + WebAssembly), Compose Multiplatform, Material 3, Koin
  feature/          Écrans et ViewModels : accueil, nouvelle partie, partie, manches, historique, joueurs, stats
  ui/               Thème, polices, navigation, formats de dates et de nombres, composants
  data/db/          Room 3 : entités, DAO, conversions ; schémas dans shared/schemas/
  data/repository/  Dépôts des joueurs et des parties
  data/backup/      Sauvegarde JSON, rappel
  composeResources/ Textes (anglais, français), polices, icônes
app/      Application Android : point d'entrée, base Room (pilote Android), fichiers de sauvegarde, Koin
web/      Version web (WebAssembly) : point d'entrée, base Room dans le navigateur, page HTML
  worker/           Web Worker SQLite (SQLite WASM, stockage OPFS), module npm local
```

Les règles de travail des agents (dont : lever les ambiguïtés avant d'implémenter) sont dans [AGENTS.md](AGENTS.md). Le détail des choix techniques est dans [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md), les règles fonctionnelles dans [docs/REGLES.md](docs/REGLES.md), les décisions dans [docs/adr/](docs/adr/), l'utilisation dans [docs/GUIDE.md](docs/GUIDE.md).

## Tests

| Type | Emplacement | Couvre |
|---|---|---|
| Unitaires (JVM et navigateur) | `domain/src/commonTest` | Table de distribution, rotation de l'écart, validation et score d'une manche (Grand Chelem, Payoo 1, paris), saisie détaillée, cumul et Score exact, cible relevée, manches héritées, classement avec ex æquo, fin et reprise de partie, choix de variantes, statistiques |
| Unitaires (JVM) | `app/src/test` | Conversions base ↔ domaine, état de l'accueil et de la partie, début de manche (écart, donneur, brouillon), saisie (rapide, détaillée, correction), ViewModels |
| Tests d'écran (Roborazzi) | `app/src/test/.../screenshots` | Accueil, nouvelle partie, partie (en cours, graphe sélectionné, terminée), début de manche, saisie (rapide, incomplète, détaillée) ; références dans `app/src/test/snapshots/` |
| Instrumentés | `app/src/androidTest` | Dépôts sur une vraie base Room : joueurs, création de partie (donneur, variantes mémorisées), saisie du début de manche, manches et paris, fin à la cible, correction, fin anticipée, reprise, duplication, thème ; migrations du schéma, de la version 1 à la version 6 |

La couverture du module `domain` doit rester d'au moins 90 % des lignes et 90 % des branches (vérifiée par la CI). Les tests instrumentés tournent sur un émulateur Android 12 dans la CI.

Après une modification volontaire de l'interface, mettre à jour les références avec le workflow « Captures de référence » (onglet Actions) sur la branche de la PR, puis vérifier chaque image dans le commentaire qu'il ajoute à la PR. Un commit d'agent (vide au besoin) lance ensuite la CI et débloque la PR.

## Conventions

- Kotlin, style officiel, règles dans `.editorconfig` ; ktlint (style `android_studio`) et detekt (`config/detekt/detekt.yml`) bloquent la CI. `.editorconfig` et `detekt.yml` sont des copies de la [référence commune](https://github.com/Apps-505/standards#fichiers-communs), vérifiées par la CI.
- Identifiants et noms de fichiers en anglais ; documentation (KDoc, docs) en français.
- Une classe publique principale par fichier, nommée comme le fichier (les petites classes très liées sont regroupées).
- Les règles du jeu vivent uniquement dans `domain`, couvertes par des tests ; l'interface ne fait aucun calcul de score.
- Toute modification du schéma Room incrémente la version de la base et fournit une migration testée ; les schémas sont exportés dans `shared/schemas/`.
- Chaînes d'interface uniquement dans `res/values` (anglais, par défaut) et `res/values-fr` (français).
- Toute modification de `main` passe par une PR dont la CI est verte, fusionnée en squash, automatiquement pour les PR des agents (ADR 0019). Titre de la PR au format [Conventional Commits](https://www.conventionalcommits.org/fr/) : `type(portée)!: description`, types `feat`, `fix`, `docs`, `style`, `refactor`, `perf`, `test`, `ci`, `build`, `chore` (ADR 0016 et 0021).
- Versions : [SemVer](https://semver.org/lang/fr/), historique dans [CHANGELOG.md](CHANGELOG.md).

## Versions et Releases

- `versionCode` : nombre de commits, calculé par la CI ; toujours croissant, une nouvelle version s'installe par-dessus la précédente. En compilation locale : 1.
- `versionName` : l'étiquette de la release ; entre deux releases, `papayoo.version` dans `gradle.properties`.

1. Un agent prépare la version : section « Non publié » du CHANGELOG passée sous le numéro de la version, `papayoo.version` mis à ce numéro dans `gradle.properties`.
2. Sur GitHub, *Releases* → *Draft a new release* : créer l'étiquette `vX.Y.Z`, *Generate release notes*, puis *Publish release*. Le workflow `release.yml` vérifie, compile et joint les APK à la Release (`papayoo-reloaded-X.Y.Z.apk`, plus `-release` si la clé de publication existe) ; `web.yml` met la version web en production. Une pré-version (*Set as a pre-release*) reçoit les APK mais n'est pas mise en ligne.

Avant de publier, l'agent lance `phones.yml` sur `main` avec la case « Avant publication ». Puis, sur un vrai iPhone si possible (5 minutes, version de test) :

- ajouter des joueurs au clavier, faire défiler « Nouvelle partie » et saisir une manche ;
- ajouter l'appli à l'écran d'accueil, puis l'ouvrir en mode avion : la partie est toujours là ;
- enregistrer la sauvegarde proposée en fin de partie.

Procédure détaillée : [README du repo standards](https://github.com/Apps-505/standards#publier-une-version-depuis-un-téléphone). Voir les ADR [0018](docs/adr/0018-numero-de-version.md) et [0020](docs/adr/0020-publication-par-une-release-github.md).

## Licences

Tous droits réservés : voir [`LICENSE`](LICENSE). Les éléments de tiers gardent leur licence :

Polices Space Grotesk et Inter, et police de symboles Noto Sans Math (version web, sous-ensemble) : SIL Open Font License 1.1 (`docs/licenses/`). Worker SQLite de la version web (`web/worker/worker.js`) : exemple d’AndroidX, Apache 2.0. Icônes des joueurs : Fluent Emoji (Microsoft), MIT ; noms des icônes : emojibase-data, MIT.

## Signature

Les versions de test sont signées avec une clé fixe, rangée dans les *Secrets* GitHub (`DEBUG_KEYSTORE_BASE64` : fichier de clé encodé en base64, `DEBUG_KEYSTORE_PASSWORD`) et jamais dans le dépôt, qui est public : chaque nouvel APK produit par la CI s'installe par-dessus le précédent sans perdre les données. Sans ces secrets (PR de Dependabot, compilation locale), l'APK est signé avec une clé jetable et ne s'installe pas par-dessus. Cette clé ne doit pas servir à publier l'application. Voir l'[ADR 0015](docs/adr/0015-cle-de-test-dans-les-secrets.md).

La version release est signée seulement si ces Secrets GitHub existent : `RELEASE_KEYSTORE_BASE64` (fichier de clé encodé en base64), `RELEASE_KEYSTORE_PASSWORD`, `RELEASE_KEY_ALIAS`, `RELEASE_KEY_PASSWORD`. Sinon, l'APK release n'est pas compilé à la release (non signé, il ne s'installerait pas) et seul l'APK de debug est joint.

## Intégration continue

- `android.yml`, à chaque push et pull request : ktlint, detekt, build debug (APK téléchargeable), tests unitaires et tests d'écran, couverture Kover, lint Android, build release ; tests instrumentés sur émulateur dans un second job.
- Sur une PR, `android.yml` et `web.yml` ne lancent que l'utile : rien à compiler pour de la documentation seule, pas d'émulateur si rien ne touche la base (chemins dans `.github/portee-ci.txt`, ADR [0022](docs/adr/0022-ci-allegee-sur-les-pr.md) et [0023](docs/adr/0023-tri-de-la-ci-partage.md)). Sur `main`, tout est vérifié.
- `web.yml`, à chaque push sur `main`, pull request et publication d'une Release : compile la version web (site téléchargeable), vérifie le verrou npm, lance le test de fumée dans Chrome (job `web`), puis met en ligne sur Cloudflare Pages (job `deploy`, à relancer seul si Cloudflare est en panne). Seul workflow à compiler le site : `android.yml` ne le fait pas.
- `phones.yml` (« Téléphones simulés »), lancé par l'agent avant de fusionner une PR qui touche la base, les sauvegardes, la version web ou une dépendance majeure, et avant chaque publication (`AGENTS.md`) : joue une partie complète dans Chrome et dans l'appli sur Android, avec captures à télécharger. Avant une publication, la case du même nom ajoute un essai court de Safari (ouverture, ajout de joueurs) sur iPhone et sur Mac. Onglet Actions → *Téléphones simulés* → *Run workflow*, sur la branche de la PR ([ADR 0024](docs/adr/0024-essais-sur-telephones-simules.md), [ADR 0030](docs/adr/0030-test-safari-minimal.md)).
- `release.yml`, à la publication d'une Release GitHub : vérifications et APK joints à la Release (workflow commun `release-android.yml` du repo `Apps-505/standards`) ; à la main ou par une PR qui le modifie : essai à blanc, APK dans les artefacts.
- `titre-pr.yml`, à chaque pull request : vérifie le format du titre (workflow partagé du repo `Apps-505/standards`).
- `nettoyer-branches.yml` (« Nettoyage des branches »), chaque lundi ou à la main (à blanc par défaut) : supprime les branches terminées et signale les autres (fichier commun, [README du repo standards](https://github.com/Apps-505/standards#nettoyage-des-branches)).
- `screenshots.yml` (« Captures de référence », workflow commun `captures-reference.yml` du repo `Apps-505/standards`), à la demande : enregistre et committe les captures de référence des tests d'écran, le schéma Room et le verrou npm, et commente la PR avec les images avant et après. Un agent vérifie les images puis pousse un commit, qui lance la CI : sur le commit du robot, les checks restent en attente d'approbation.
- **Dependabot est en pause** depuis le 2026-12-26 (stand-by) : plus de PR de mise à jour, sauf correctif de sécurité. Pour reprendre, supprimer les lignes `open-pull-requests-limit: 0` de `.github/dependabot.yml`.
- Hors pause, Dependabot propose chaque semaine une PR pour toutes les dépendances Gradle, une pour les actions GitHub et une par dossier npm (`web/worker`, `web/smoke`). `dependabot-automerge.yml` active la fusion automatique d'une PR sans version majeure (en `0.x`, 0.5 → 0.6 compte comme majeure) : GitHub la fusionne quand la CI est verte. Une PR avec une majeure, ou rouge, reste ouverte pour le propriétaire. `dependabot-apres-fusion.yml` relance ensuite la CI et la version de test web sur `main` (ADR 0017).
- Les étapes communes aux applis d'Apps-505 (préparation Java et Gradle, version, clé de test, tests sur émulateur, tri des vérifications, fusion automatique des PR de Dependabot) sont des actions partagées du repo [Apps-505/standards](https://github.com/Apps-505/standards#actions-de-ci-partagées). Une CI dépassée par un nouveau commit de la même branche est annulée.
