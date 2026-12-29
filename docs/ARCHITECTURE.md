# Architecture de Papayoo Reloaded

## Vue d'ensemble

L'application suit l'architecture recommandée par Google (*Guide to app architecture*), comme Click2Play : couche **UI** (Compose + ViewModel), couche **domaine** (modèles et règles), couche **données** (Room). Différence : le domaine est un **module Gradle à part, en Kotlin pur** (voir [ADR 0002](adr/0002-module-domain-kotlin-pur.md)).

```
 ┌──────────── app (Android) ────────────┐  ┌──────────── web (navigateur) ──────────┐
 │ MainActivity, Application, Koin :      │  │ main() (ComposeViewport), Koin :        │
 │ base Room (pilote Android), fichiers   │  │ base Room (Web Worker SQLite WASM/OPFS) │
 └───────────────────┬───────────────────┘  │ index.html, worker/, _headers           │
                     │                      └───────────────────┬────────────────────┘
                     ├──────────────────────────────────────────┘
 ┌──────── shared (Android + web) ────────┐   ┌───── domain (JVM + web) ─────┐
 │ feature/  écrans ⇄ ViewModels          │──►│ model/  Variants, RoundInput │
 │ ui/       thème, navigation, formats   │   │ rules/  RoundScorer, ...     │
 │ data/     Room 3, dépôts, sauvegarde   │   │ stats/  PlayerStats          │
 │ composeResources/ textes, polices      │   └──────────────────────────────┘
 └────────────────────────────────────────┘
```

Règle de dépendance : `app` et `web` → `shared` → `domain`. L'interface entière (`App()`) est commune ; chaque point d'entrée ne fournit que sa base, ses fichiers et démarre Koin avec `repositoryModule` et `viewModelModule` (communs) plus son module de données. `domain` ne dépend de rien (ni Android, ni bibliothèque). `shared` est en Kotlin Multiplatform (Android et WebAssembly) : son code commun n'utilise aucune API d'Android ni de Java ; ce qui en dépend est déclaré en `expect` et fourni par plateforme (`androidMain`, `wasmJsMain`) : sélecteurs de fichiers et partage. Voir [ADR 0011](adr/0011-kotlin-multiplatform.md). Les écrans ne connaissent que les interfaces de dépôts (`GameRepository`, `PlayerRepository`, `SettingsRepository`), ce qui permet de les tester avec des doublures.

## Le moteur de règles (`domain`)

Tout est **sans état** : on fournit les données, on obtient un résultat. La base de données ne stockera que ce qui a été saisi ; scores cumulés, classement et statistiques sont toujours recalculés. Une manche corrigée corrige donc tout le reste.

| Élément | Rôle |
|---|---|
| `DealRules` | Cartes par joueur, cartes de l'écart, retrait des « 1 » à 7 et 8 joueurs |
| `PassPlanner` | Destinataire de l'écart à chaque manche selon la rotation choisie |
| `RoundInput` | Saisie d'une manche : points des plis, Papayoo, Payoo 1, paris |
| `CardTally` | Saisie détaillée : Payoos cochés → points des plis, cartes manquantes ou en double |
| `RoundScorer` | Validation de la saisie et score de la manche (Grand Chelem, Payoo 1 bonus, paris) |
| `GameEngine` | Rejoue les manches et les changements de paramètres : règles de chaque manche (`RoundRules`), cumul, Score exact, cible atteinte |
| `SetupChange`, `GameEditing` | Modifier une partie en cours : joueurs, variantes, donneur, sens, cible, à partir de la prochaine manche |
| `Ranking` | Classement, ex æquo, gagnants |
| `ValueSummary`, `PlayerStats` | Moyenne, médiane, min, max, écart type, paris, victoires… |

### Points de conception

- **Ordre des joueurs** : la liste suit le sens des aiguilles d'une montre ; le suivant est le voisin de gauche. L'écart se calcule par un décalage de places.
- **Cible par manche** : chaque manche enregistre la cible en vigueur. Reprendre une partie terminée en relevant la cible ne réécrit pas les divisions par deux déjà faites (Score exact).
- **Manches héritées** : une partie dupliquée copie toutes les manches, marquées `inherited`. Elles comptent dans ses scores mais pas dans les statistiques, pour ne pas compter deux fois la même manche.
- **Variantes désactivées** : une partie créée avec l'interrupteur désactivé enregistre `Variants.NONE`. Les dernières variantes utilisées sont mémorisées à part (table `last_variants`), pour les proposer à la partie suivante.
- **Arrêt anticipé** : une partie peut être déclarée terminée avant la cible ; le classement est celui du moment (`GameForStats.finished`).

## Données (`shared/data`, base créée dans `app`)

### Base Room 3 (`papayoo.db`, voir [ADR 0011](adr/0011-kotlin-multiplatform.md))

| Table | Rôle | Clés |
|---|---|---|
| `players` | Joueurs connus, avec leur icône ([ADR 0013](adr/0013-icones-des-joueurs.md)) | `id` auto, `name` unique |
| `games` | Partie : cible, fin (date, arrêt manuel), partie d'origine si copie, variantes (colonnes `variant_*`), premier donneur et sens de rotation, couleur du Papayoo saisie au début de la manche en cours, mode de saisie de sa fin (`draft_detailed`) | `id` auto |
| `game_players` | Place de chaque joueur (`seat` dans le sens des aiguilles d'une montre) | (`game_id`, `seat`) ; (`game_id`, `player_id`) unique |
| `rounds` | Manche : numéro, cible en vigueur, héritée ou non, Papayoo, Payoo 1 | `id` auto ; (`game_id`, `number`) unique |
| `round_scores` | Points des plis et annonce de chaque joueur | (`round_id`, `player_id`) |
| `last_variants` | Une ligne : derniers réglages de variantes et état de l'interrupteur | `id` = 0 |
| `draft_bets` | Paris annoncés au début de la manche en cours (la couleur du Papayoo est dans `games.draft_papayoo_suit`) | (`game_id`, `player_id`) |
| `draft_scores` | Saisie de fin de la manche en cours, pas encore validée : points, Papayoo, Payoo 1 et Payoos cochés de chaque joueur ([ADR 0026](adr/0026-saisie-de-fin-de-manche-en-base.md)) | (`game_id`, `player_id`) |
| `app_settings` | Une ligne : réglages de l'application (thème) | `id` = 0 |
| `setup_changes` | Changement de paramètres en cours de partie, valable à partir de `before_round` : variantes, donneur de cette manche, sens, cible avant/après ([ADR 0012](adr/0012-modifier-une-partie.md)) | `id` auto ; (`game_id`, `before_round`) unique |
| `setup_change_players` | Joueurs présents après un changement, à leur place ; score d'arrivée de ceux qui arrivent | (`change_id`, `seat`) |

- Supprimer une partie supprime ses joueurs placés et ses manches (CASCADE) ; un joueur utilisé dans une partie ne peut pas être supprimé (RESTRICT).
- Les variantes sont stockées en colonnes ; leurs codes texte (`VariantsMapper`) sont figés.
- Opérations à plusieurs étapes (ajout de manche puis fin de partie, duplication…) dans une transaction (`withTransaction`).

### Versions du schéma

| Version | Changement | Migration |
|---|---|---|
| 1 | Schéma initial | — |
| 2 | Premier donneur et sens de rotation, saisie du début de manche (`draft_bets`, `games.draft_papayoo_suit`), réglages (`app_settings`) | Automatique (`AutoMigration`), testée par `MigrationTest` |
| 3 | Dernière activité d'une partie (`games.last_activity_at`), date du dernier export et report du rappel (`app_settings`) | Automatique, testée par `MigrationTest` |
| 4 | Changements de paramètres en cours de partie (`setup_changes`, `setup_change_players`) | Automatique, testée par `MigrationTest` |
| 5 | Icône des joueurs (`players.icon`) | Automatique, testée par `MigrationTest` |
| 6 | Sauvegarde de fin de partie : fichier automatique, proposition, restauration répondue, message de stockage (`app_settings`) | Automatique, testée par `MigrationTest` |
| 7 | Saisie de fin de manche pas encore validée (`draft_scores`, `games.draft_detailed`) | Automatique, testée par `MigrationTest` |

### Sauvegarde (`shared/data/backup` ; fichiers Android dans `app`, voir [ADR 0010](adr/0010-sauvegarde-json.md))

| Élément | Rôle |
|---|---|
| `BackupFile` | Format du fichier JSON (versionné) |
| `BackupMapper` | Données ↔ fichier ; vérification complète à la lecture (règles du domaine) |
| `BackupRepository` | Export, import en une transaction (fusion ou remplacement) |
| `BackupFileStore` / `BackupFiles` | Lecture et écriture des documents choisis, copie partagée par `FileProvider`. Android vide un document avant de l'écrire : `BackupFiles` garde donc d'abord la nouvelle sauvegarde dans l'appli (`PendingBackup`). Écriture refusée : la précédente est remise ; appli arrêtée au milieu : `MainActivity` termine l'écriture au démarrage suivant. |
| `BackupReminder` | Quand afficher le rappel de sauvegarde (jamais si la sauvegarde automatique est active) |
| `EndOfGameBackupViewModel` | Sauvegarde à chaque fin de partie (`GameRepository.finishedGames`), fenêtres associées ([ADR 0014](adr/0014-sauvegarde-fin-de-partie-et-pwa.md)) |
| `PlatformFeatures` | Mode de sauvegarde (automatique ou proposée), installation, protection du stockage, mise à jour (une implémentation par plateforme) |

### Dépôts

- `PlayerRepository` : liste et ajout (nom nettoyé, non vide, unique sans tenir compte de la casse).
- `GameRepository` : création (mémorise le dernier choix de variantes), ajout, correction et suppression de manche, fin anticipée, reprise (cible relevée si besoin), duplication, suppression de partie (les manches propres à la partie supprimée cessent d'être héritées dans ses copies directes).

## Faire évoluer l'application

- **Nouvel écran** : `feature/<nom>/` avec `<Nom>Screen.kt` (Route + Screen sans état) et `<Nom>ViewModel.kt`.
- **Schéma Room** : incrémenter `PapayooDatabase.version`, ajouter une migration et son test. Le nouveau schéma exporté (`shared/schemas/`) est committé par le workflow « Captures de référence », qui refuse toute modification d'un schéma déjà publié.
- **Synchronisation** (plus tard) : nouvelle implémentation des interfaces de dépôts, liée dans `data/di/DataModule.kt`.

## Interface (`shared/feature`, `shared/ui`)

Voir [ADR 0005](adr/0005-interface.md).

| Écran | Fichiers | Rôle |
|---|---|---|
| Accueil | `feature/home/` | Partie en cours (classement), nouvelle partie, 3 dernières parties terminées ; menu ⋮ (thème, export, partage, import), rappel de sauvegarde |
| Nouvelle partie | `feature/newgame/` | Joueurs (placement, nouveau joueur, premier donneur), sens de rotation, score cible, variantes ; ouvre la partie créée |
| Partie | `feature/game/` | Classement, graphe de progression (sélection d'un joueur), tableau des manches (correction), suppression de la dernière manche, fin anticipée, reprise et duplication |
| Début de manche | `feature/round/RoundStart*` | Donneur, écart (qui donne à qui), couleur du Papayoo (dé virtuel), paris ; enregistrés aussitôt |
| Fin de manche | `feature/round/RoundEntry*` | Saisie rapide ou détaillée, résultat de chaque joueur, validation ; correction d'une manche (paris compris) |
| Historique | `feature/history/` | Recherche (joueur, date), filtre, reprise et duplication (choix de la cible), suppression |
| Joueurs | `feature/players/` | Joueurs connus, parties jouées et victoires |
| Statistiques d'un joueur | `feature/stats/` | Partie en cours ou toutes les parties : indicateurs, répartition, dernières places ; ouverte aussi depuis le classement d'une partie |

- Textes, pluriels, polices et icônes : ressources Compose Multiplatform (`shared/src/commonMain/composeResources/`). Différences avec Android, vérifiées par `StringResourcesTest` : arguments toujours numérotés (`%1$d`), apostrophes typographiques (’) au lieu de `\'`, mêmes clés en anglais et en français.
- Dates et nombres : `ui/format` (kotlinx-datetime ; noms des mois et des jours et séparateur décimal dans les ressources).
- Chaque écran : `<Nom>Route` (ViewModel fourni par Koin, navigation) et `<Nom>Screen` sans état, testé par des captures.
- L'état de l'accueil est calculé par `HomeUiMapper` (fonction pure, testée) à partir des parties et des joueurs.
- Boutons : toujours ceux de `ui/components/Buttons.kt` (choix et emplacement : [ADR 0029](adr/0029-boutons-communs.md)).
- Navigation : `ui/navigation/PapayooNavHost.kt`. Barre du bas (Accueil, Historique, Joueurs) sur ces trois écrans seulement ; parcours d'une partie : Accueil → Nouvelle partie → Partie → Début de manche → Fin de manche → Partie.
- La logique de saisie (`RoundEntryLogic`) et les états d'écran (`GameUiMapper`, `RoundStartUiMapper`) sont des fonctions pures, testées sur la JVM.

## Version web (`web`)

- `main()` démarre Koin (`webDataModule`), précharge la police de symboles puis affiche `App()` dans la page (`ComposeViewport`).
- Base : même base Room 3 (`papayoo.db`, mêmes schémas et migrations), servie par `WebWorkerSQLiteDriver` (`androidx.sqlite:sqlite-web`) et un Web Worker : `web/worker/worker.js`, exemple d'AndroidX, copié avec un délai d'attente allongé (SQLite WASM, `@sqlite.org/sqlite-wasm`), module npm local. La base est dans l'espace de fichiers privé du site (OPFS) : elle survit au rechargement.
- `DatabaseGate` (`feature/startup`) remplace l'appli par `DatabaseErrorScreen` si la base échoue ou ne répond pas en 75 s.
- Le VFS « opfs » de SQLite exige une page isolée (en-têtes COOP/COEP) : `web/webpack.config.d/` pour le serveur de développement, `web/src/wasmJsMain/resources/_headers` pour Cloudflare Pages.
- Navigation : `bindToBrowserNavigation()` relie l'historique du navigateur (bouton et geste Retour) ; l'adresse vient des `@SerialName` des destinations (`#partie/12`).
- Grand écran : contenu limité à 640 dp et centré (aussi sur tablette Android).
- Polices : le navigateur ne fournit aucune police de secours à Compose ; `web/src/commonMain/composeResources/font/symbols.ttf` (sous-ensemble de Noto Sans Math : ♠ ♥ ♦ ♣, flèches, ✓, ⋮, ≤ ≥) est préchargé comme police de secours. Un nouveau symbole dans les textes doit y être ajouté.
- Build : `./gradlew :web:wasmJsBrowserDistribution` → `web/build/dist/wasmJs/productionExecutable/` ; essai local : `./gradlew :web:wasmJsBrowserDevelopmentRun`.
- Mise en ligne (workflow `web.yml`, Cloudflare Pages, projet `papayoo-reloaded`) : publication d'une Release GitHub `vX.Y.Z`, hors pré-version ([ADR 0020](adr/0020-publication-par-une-release-github.md)) → https://papayoo-reloaded.pages.dev ; `main` → https://main.papayoo-reloaded.pages.dev (version de test) ; PR → https://pr-N.papayoo-reloaded.pages.dev. Secrets `CLOUDFLARE_API_TOKEN` (Account › Cloudflare Pages › Edit) et `CLOUDFLARE_ACCOUNT_ID`.
- Pont vers le navigateur : `web/src/wasmJsMain/resources/papayoo-web.js` (fichiers de sauvegarde, partage, installation, mise à jour, protection du stockage), déclaré en Kotlin dans `shared/src/wasmJsMain/.../platform/PapayooWebApi.kt` ; `WebBackupFiles` et `WebPlatformFeatures` s'appuient dessus ([ADR 0014](adr/0014-sauvegarde-fin-de-partie-et-pwa.md)).
- Affichage perdu : Compose ne rétablit pas un contexte WebGL coupé par le navigateur, et l'écran resterait blanc. `papayoo-web.js` recharge alors la page ; le test de fumée simule cette coupure.
- Icône et nom sur l'écran d'accueil : « Papayoo + » (`launcher_name` sur Android ; `short_name` du manifeste et `apple-mobile-web-app-title` sur le web), alors que l'appli s'appelle « Papayoo Reloaded » (`app_name`, `name`). Même dessin des deux côtés, à modifier ensemble : `icons/icon.svg` (onglet du navigateur) et les PNG qui en sont tirés, réduits à 256 couleurs pour alléger la version hors ligne (écran d'accueil, où l'iPhone n'accepte pas le SVG) (web), `ic_launcher_background`, `ic_launcher_foreground` et `ic_launcher_monochrome` (Android, icônes à thème).
- Hors ligne et installation : `sw.js` (service worker), `manifest.webmanifest`, `icons/` ; `offline-files.json`, `offline-icons.json` et l'empreinte de version sont produits à la fin de `wasmJsBrowserDistribution`. `offline-icons.json` réunit toutes les images vectorielles, dont les 412 icônes des joueurs : le service worker les télécharge en une requête, puis range chacune sous sa propre adresse dans le cache.
- Dépendances npm figées par `kotlin-js-store/wasm/yarn.lock` (mis à jour par le workflow « Captures de référence », vérifié par la CI).

## Outillage

| Sujet | Choix | Détail |
|---|---|---|
| Langage, build | Kotlin, Gradle (catalogue `libs.versions.toml`), Kotlin intégré à AGP | [ADR 0001](adr/0001-android-natif.md) |
| Injection | Koin | [ADR 0011](adr/0011-kotlin-multiplatform.md) |
| Qualité, tests, CI | ktlint, detekt, Kover, lint, Roborazzi, tests instrumentés | [ADR 0007](adr/0007-qualite-et-tests.md) |
| Dépendances, versions, signature | SemVer, Releases | [ADR 0008](adr/0008-dependances-et-publication.md), [0015](adr/0015-cle-de-test-dans-les-secrets.md), [0018](adr/0018-numero-de-version.md), [0020](adr/0020-publication-par-une-release-github.md) |
| Mises à jour des dépendances | Dependabot : PR groupées, fusion auto sans majeure si CI verte ; en pause depuis le 2026-12-26 (stand-by) | [ADR 0017](adr/0017-dependabot-fusion-automatique.md) |

### Contournements en place

À revoir à chaque mise à jour majeure ; chacun est commenté dans le fichier concerné.

| Contournement | Fichier | Raison | À retirer quand |
|---|---|---|---|
| Dépôts Node.js, Yarn, Binaryen déclarés, mode `PREFER_SETTINGS` | `settings.gradle.kts` | Le plugin Kotlin les ajoute dans le projet, ce que le mode strict interdit | Le plugin Kotlin permet de les déclarer autrement |
| Kotlin de detekt forcé (`detektKotlin`) | `build.gradle.kts` racine | detekt 1.x est compilé avec Kotlin 2.0.21 | passage à detekt 2 |
| `compileSdk` 37 révision mineure 1 | `app/build.gradle.kts` | exigé par les bibliothèques Compose de décembre 2026 | — (réglage normal) |

### Pièges connus

Dans les sections « Pièges » du dossier [`regles/`](https://github.com/Apps-505/standards/tree/main/regles) du repo standards, surtout [`pieges-code.md`](https://github.com/Apps-505/standards/blob/main/regles/pieges-code.md) ; un nouveau piège s'y ajoute (règles communes, § 11).

## À venir

- Saisie par photo des plis (V2), synchronisation entre téléphones.
- Première version publiée : pas encore, décision du propriétaire du 2026-12-23. Le numéro reste à choisir ; la clé de publication est à créer avant (`regles/publication.md` du repo standards).
- Essais sur un vrai téléphone, que les téléphones simulés ([ADR 0024](adr/0024-essais-sur-telephones-simules.md)) ne remplacent pas : installation sur l'écran d'accueil, fluidité, conservation des données après plusieurs semaines.
