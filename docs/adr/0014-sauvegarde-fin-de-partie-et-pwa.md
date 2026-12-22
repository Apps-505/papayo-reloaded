# 0014 — Sauvegarde de fin de partie, version hors ligne et installable (lot 3)

- Date : 2026-12-22
- Statut : acceptée

## Contexte

Règles dans `REGLES.md`, parties 7 (« Sauvegarde ») et 8 (« Version web »). Les deux plateformes diffèrent : l'appli Android peut réécrire un fichier choisi une fois (accès permanent du sélecteur de documents) ; dans le navigateur, seuls Chrome et Edge le permettent (API File System Access), Safari et Firefox ne savent que télécharger un nouveau fichier.

## Décision

- **`PlatformFeatures`** (code commun, une implémentation par plateforme, fournie par Koin) : mode de sauvegarde de fin de partie (`AUTO` ou `PROPOSE`), option d'installation, protection du stockage, mise à jour disponible. Android : `AUTO`, le reste sans objet.
- **Fin de partie** : `GameRepository.finishedGames` émet à chaque partie terminée (cible atteinte ou arrêt) ; `EndOfGameBackupViewModel`, présent sur tous les écrans (`App`), écrit la sauvegarde complète (même contenu que l'export) ou affiche la fenêtre utile (choix du fichier, autorisation, échec, proposition). Réglages en base (schéma version 6) : fichier automatique, proposition activée, restauration répondue, message de stockage montré.
- **Pont JavaScript** (`web/src/wasmJsMain/resources/papayoo-web.js`, objet `papayooWeb`, déclarations Kotlin dans `PapayooWebApi.kt`) plutôt que des appels JavaScript dispersés dans le Kotlin : les API du navigateur (sélecteurs de fichiers, IndexedDB, partage, `beforeinstallprompt`, service worker, `navigator.storage.persist`) restent en JavaScript, testables à la main dans la console ; le Kotlin n'en voit que des fonctions à promesses. Les fichiers sont désignés par une adresse texte (`mem:N`, `download:nom`, `idb:auto`) comme les `content://` d'Android, ce qui garde `BackupFileStore` commun.
- **Fichier automatique sur le web** : sa poignée est gardée dans IndexedDB ; le navigateur exige un nouvel accord après chaque redémarrage, demandé par une fenêtre « Autoriser » (l'accord doit suivre un appui).
- **Hors ligne** : service worker (`sw.js`) écrit à la main, sans bibliothèque. À la fin du build, une tâche Gradle liste tous les fichiers du site (`offline-files.json`, icônes comprises) et inscrit leur empreinte dans `sw.js` : un nouveau site donne une nouvelle empreinte, donc une installation en arrière-plan, puis le bandeau « Nouvelle version disponible ». Fichiers servis depuis le cache, réseau en secours ; les en-têtes COOP/COEP sont conservés dans le cache, la base reste donc utilisable hors ligne. Le test de fumée vérifie un rechargement sans réseau.
- **Installation** : manifeste web, icônes (dont « maskable »), balises Apple ; entrée de menu selon `beforeinstallprompt` (Android) ou instructions (iPhone).
- **Version affichée** (`À propos`) : propriété `papayoo.version` de `gradle.properties`, utilisée pour `versionName` et pour la classe générée `AppInfo` (code commun).

## Conséquences

- Une nouvelle API du navigateur s'ajoute dans `papayoo-web.js` et dans `PapayooWebApi`.
- `offline-files.json` et l'empreinte sont produits par `wasmJsBrowserDistribution` : le serveur de développement n'a pas de version hors ligne.
- Le service worker ne fonctionne qu'en HTTPS ou sur `localhost`.
