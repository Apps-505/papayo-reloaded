# 0011 — Kotlin Multiplatform pour une version web

- Date : 2026-12-21
- Statut : acceptée — remplace en partie les ADR 0004 (Room 2.8) et 0006 (Hilt)

## Contexte

Une web app installable (Android et iPhone) est demandée, en gardant l'appli Android. L'étude de faisabilité compare une réécriture en TypeScript et le passage à Kotlin Multiplatform ; voir `docs/` et l'étude partagée.

## Décision

Passer le projet à Kotlin Multiplatform, avec l'interface en Compose Multiplatform (cible web en WebAssembly), en quatre lots :

1. **Socle** : module `domain` multiplateforme (JVM + WebAssembly, tests sur les deux) ; Room 2.8 → **Room 3** (`androidx.room3`, multiplateforme, pilote SQLite d'Android, pilote web plus tard) ; Hilt → **Koin** (multiplateforme) ; puis code commun pour les données et les écrans.
2. **Cible web** : écrans dans le navigateur, stockage web.
3. **Sauvegarde et hors ligne** : sauvegarde automatique en fin de partie quand le navigateur le permet, restauration proposée si aucune donnée, installation (PWA).
4. **CI, hébergement, recette** : Cloudflare Pages, mise en ligne à chaque étiquette `vX.Y.Z`, adresse de test par PR.

À chaque étape, l'appli Android reste publiable et ses tests (unitaires, captures, émulateur) passent.

## Conséquences

- Room 3 : nouveau paquet, transactions par `withWriteTransaction`, relations en `parentColumns`/`entityColumns`, tests de migration sur l'API des pilotes. Schéma inchangé : les bases existantes s'ouvrent sans migration.
- Koin : modules `dataModule` et `viewModelModule`, ViewModels par `koinViewModel()`, `SavedStateHandle` fourni par Koin. Plus de génération de code ni de contournement `kotlin-metadata-jvm`.
- Les noms des tests du module `domain` n'ont plus d'espaces (interdits sur la cible web).
- Module `shared` (plugin Android-KMP d'AGP 9) : données, écrans, thème et navigation communs ; l'appli Android ne garde que son point d'entrée, la base (pilote Android) et les fichiers. La CI compile le code commun pour WebAssembly à chaque push.
- Ressources Compose Multiplatform au lieu des ressources Android : arguments numérotés, pas d'échappement `\'` (vérifié par un test) ; dates avec kotlinx-datetime.
- Lot 2 : module `web` ; base Room 3 servie par `WebWorkerSQLiteDriver` et le worker d'exemple d'AndroidX (SQLite WASM, OPFS, en-têtes COOP/COEP nécessaires) plutôt qu'un worker maison : le protocole est celui d'AndroidX, la mise à jour se limite à recopier le fichier. VFS « opfs » plutôt que « opfs-sahpool » : il fonctionne avec plusieurs onglets ouverts. Modules Koin : `repositoryModule` commun, un module de données par plateforme ; câblage vérifié par un test (`KoinModulesTest`).
- Le projet préfère les dépôts déclarés dans `settings.gradle.kts` : Node.js, Yarn et Binaryen y sont déclarés pour la cible web.
