# Changelog

Toutes les évolutions notables du projet. Format : [Keep a Changelog](https://keepachangelog.com/fr/1.1.0/), versions : [SemVer](https://semver.org/lang/fr/).

## [Non publié]

### Ajouté

- Partie ouverte depuis l'historique ou l'accueil : boutons « Reprendre » et « Dupliquer » sous le classement d'une partie terminée, « Dupliquer » en bas d'une partie en cours. Après une duplication, la copie s'ouvre.

### Modifié

- Nouvelle partie et modification d'une partie : l'explication du choix du donneur est maintenant juste sous la liste des joueurs.
- Boutons identiques sur tous les écrans : mêmes tailles, mêmes arrondis, « Dupliquer » toujours avec un contour. Les actions de suppression sont en rouge, et le texte des boutons orange n'est plus vert en affichage sombre (ADR 0029).

### Corrigé

- Android : une sauvegarde coupée au milieu (application arrêtée, stockage plein) ne fait plus perdre la sauvegarde précédente.
- Fin de partie : l'écran remonte en haut pour montrer le gagnant, resté caché au-dessus du classement.

### Projet

- Application en stand-by, au profit d'une autre : signalé dans le `README.md`, et mises à jour hebdomadaires des dépendances en pause. Aucun effet sur l'application.
- Essais avant publication : l'ouverture de l'appli et l'ajout de joueurs sont aussi vérifiés dans Safari sur Mac, plus récent que celui de l'iPhone simulé, avec contrôle de l'image affichée. Safari n'est plus essayé avant chaque fusion (ADR 0030). Aucun effet sur l'application.
- Agents : le hook de rappel des règles leur donne aussi les pièges connus du code (fichier commun).
- Modèle de PR : un bug corrigé vient avec un test qui échouait avant la correction (fichier commun).
- Agents : le hook de rappel leur donne aussi la stratégie de test commune (`regles/tests.md`) (fichiers communs).
- Agents : le hook de rappel leur donne aussi les règles communes sur les variantes d'un jeu (`regles/variantes.md`) (fichier commun).
- Agents : le hook de rappel leur donne aussi les règles de design (`regles/design.md`, `regles/pages.md`) quand ils touchent à un écran, un widget, un texte ou une image (fichier commun).
- Site testé dans Chrome et mis en ligne par deux jobs séparés : une panne de Cloudflare ne bloque plus les fusions.
- Tests : 90 % des branches des règles couvertes au minimum, en plus des lignes.
- Agents : le hook de rappel leur donne aussi les règles des variantes (`regles/variantes.md`) quand ils touchent aux réglages d'une partie (fichier commun).

## [0.1.0] - 2026-12-25

Première version publiée, en version d'essai.

### Projet

- « À propos » : lien vers la politique de confidentialité (`PRIVACY.md`), demandée par le Play Store, avec une adresse de contact dédiée aux applis.
- `LICENSE` : tous droits réservés, le repo restant public pour être consulté. Décision du propriétaire du 2026-12-24.
- Nettoyage hebdomadaire des branches terminées, commun aux repos d'Apps-505. Aucun effet sur l'application.
- Sessions cloud : bibliothèques téléchargées par un miroir de Maven Central, qui refuse par moments les requêtes (hook commun). Aucun effet sur l'application.
- Modèle de PR : cases pour la documentation fonctionnelle et pour les pièges trouvés en travaillant ; pièges connus déplacés de `docs/ARCHITECTURE.md` vers `regles/code.md` du repo standards. Aucun effet sur l'application.
- Hook de rappel : l'agent reçoit les règles communes au moment où son action en relève. Aucun effet sur l'application.
- Essais sur téléphones simulés, à la demande : une partie complète jouée dans Safari sur iPhone, dans Chrome et dans l'appli sur Android (ADR 0024).
- Essais sur téléphones simulés lancés par l'agent avant de fusionner une PR à risque (base, sauvegardes, version web, dépendance majeure) et avant chaque publication (`AGENTS.md`).
- Essais sur iPhone simulé : seulement avant une publication ou pour le code propre au web, simulateur démarré pendant la compilation, trois minutes pour le premier chargement, partie rejouée une fois si le simulateur tombe en panne (ADR 0027). Aucun effet sur l'application.
- CI : le tri des vérifications utiles sur une PR passe dans une action partagée d'Apps-505/standards, sans changement de comportement (ADR 0023).
- Fichiers communs aux applis d'Apps-505, copiés du repo standards et comparés par la CI : hook de démarrage, procédures pour les agents (`.claude/skills/`), modèle de PR, formulaire d'évolution, modèle d'ADR. Formulaire de bug aligné entre les applis.
- La CI refuse tout avertissement du compilateur Kotlin ; la compilation locale les signale sans échouer.
- Outils de test AndroidX alignés sur click2play : `core` et `runner` 1.7.0, `ext:junit` 1.3.0. Aucun effet sur l'application.
- Hook de démarrage et `AGENTS.md` adaptés aux règles communes découpées par sujet (`regles/` du repo standards).
- Avertissements du compilateur Kotlin corrigés, dans le code et les tests. Aucun changement visible.
- Dispatcher des accès aux fichiers de sauvegarde (Android) injecté par Koin, au lieu d'être écrit en dur (règle commune). Aucun changement visible.
- CI plus rapide sur les PR : ni compilation ni test pour de la documentation seule, tests sur émulateur seulement si la base peut être touchée ; tout reste vérifié sur `main` (ADR 0022).
- CI : la version web n'est plus compilée et testée deux fois ; « Web » s'en charge seul, avec le site téléchargeable, les captures du test de fumée et le contrôle du verrou npm, repris de « Android CI ».
- Documentation alignée sur le code et les règles communes : sauvegarde de fin de partie et message de stockage précisés dans `docs/REGLES.md`, « Pièges connus » dans `docs/ARCHITECTURE.md`, types de commit `style` et `perf` (ADR 0021).
- `.editorconfig` et `detekt.yml` communs aux applis d'Apps-505, comparés à la référence par la CI ; les écrans Compose sont exemptés des limites de longueur, de complexité et de paramètres.
- Publication par une Release GitHub, faisable depuis un téléphone (ADR 0020) : workflow commun d'Apps-505/standards, contrôle de l'étiquette et du CHANGELOG, APK `papayoo-reloaded-X.Y.Z.apk` (et `-release` si la clé de publication existe), avertissement dans la Release en cas d'échec ; la version web passe en production à la publication, pas pour une pré-version.
- CI : étapes communes (préparation, version, clé de test, tests sur émulateur, Dependabot) reprises des actions partagées d'Apps-505/standards ; tests sur émulateur avec cache de l'émulateur ; nouvelles tentatives de téléchargement en cas d'erreur 429 de Maven Central ; « Android CI » annule une exécution dépassée et n'a plus que les permissions de lecture.
- Hook de démarrage Claude Code : les règles communes (`RULES.md` du repo standards) sont chargées à chaque session, avec un avertissement si elles sont inaccessibles.
- `AGENTS.md` réduit aux règles propres au projet ; les règles communes sont dans `RULES.md` du repo standards.
- `main` protégée (PR et CI verte obligatoires), fusion en squash uniquement, titre des PR vérifié au format Conventional Commits (ADR 0016).
- PR des agents fusionnées automatiquement quand la CI est verte ; workflow partagé du titre appelé sur `main` du repo standards (ADR 0019).
- Dependabot : une seule PR pour toutes les dépendances Gradle, une pour les actions GitHub, une par dossier npm ; fusion automatique seulement sans version majeure ; CI et version de test web relancées sur `main` après la fusion (ADR 0017).
- Numéro de version calculé par la CI : `versionCode` = nombre de commits (les versions installées se mettent à jour par-dessus), `versionName` = étiquette de la release (ADR 0018).
- Le workflow « Captures de référence » (avant : « Screenshot references ») est commun aux applis d'Apps-505, commente la PR avec les images avant et après, et refuse `main`. Un agent vérifie les images puis pousse un commit pour lancer la CI.
- La CI refuse une PR qui modifie un schéma Room déjà publié.

### Sécurité

- La clé de signature des versions de test n'est plus dans le dépôt, devenu public : elle est rangée dans les Secrets GitHub. **Désinstaller une fois l'appli avant d'installer cette version** (exporter une sauvegarde avant, puis l'importer) : Android refuse une mise à jour signée avec une autre clé.

### Corrigé

- Version web : dans Safari 27.2, l'écran restait vide et l'appli plantait à l'ouverture de « Nouveau joueur ». C'est un défaut de Safari, contourné en attendant que tous les appareils aient Safari 27.3.
- Version web : après un rechargement de la page pendant la saisie, « Valider la manche » enregistrait la manche mais laissait l'écran de saisie ouvert. La partie s'affiche maintenant.
- Version web sur téléphone : le clavier numérique s'ouvre pour toutes les cases de nombres (points, paris, cible), au lieu du clavier complet. Ces cases n'acceptent plus que des chiffres.
- Version web : quand le navigateur coupe l'affichage graphique de la page (surtout sur iPhone), l'écran restait blanc. La page se recharge maintenant seule au bout de 3 secondes et rouvre le même écran.
- Version web : la version hors ligne se télécharge plus vite à la première visite. Les images sont réunies en un seul fichier, au lieu de plus de 400 téléchargements (sur iPhone simulé : 15 s au plus, contre 50 s ou plus).
- Version web : avec un réseau ou un téléphone lent, l'appli pouvait s'ouvrir sans sa base de données et ne rien enregistrer, sans le dire. Elle attend maintenant la base jusqu'à une minute, au lieu de 4 secondes.
- Version web : l'écran restait blanc à l'ouverture d'une partie, ou à l'accueil s'il y avait une partie terminée. Les noms des mois, chargés en différé par le navigateur, étaient lus trop tôt.

### Modifié

- Design commun aux applis d'Apps-505 : fond vert très pâle, cartes blanches, affichage sombre plus chaud ; les couleurs ne suivent plus le fond d'écran du téléphone (ADR 0025).
- Donneur : nouvelle icône (cartes en éventail), pleine et orange pour le donneur, avec la mention « Donneur » sous son nom. L'explication du choix est au-dessus des joueurs, et l'icône accompagne le nom du donneur sur l'écran de la partie et au début de la manche.
- Accueil sans partie : une illustration et une explication accompagnent le bouton « Nouvelle partie ».
- Textes en français plus neutres, sans « vous ».
- Fin de manche : le compteur part de 250 et descend à 0 (« Reste : 177 »). Placé au-dessus des cases, il reste visible quand l'écran défile.
- Icônes des joueurs agrandies d'environ 25 % dans toute l'appli.
- Nouvelle icône, sur Android et en version web : les quatre couleurs du jeu autour du 7. Nom « Papayoo + » sous l'icône ; l'appli s'appelle toujours « Papayoo Reloaded » partout ailleurs. Avec les icônes à thème d'Android, les symboles restent visibles (avant : une carte vide).
- Socle multiplateforme (lot 1 de la version web) : règles en Kotlin Multiplatform, testées sur JVM et WebAssembly ; Room 3 ; Koin à la place de Hilt ; données, écrans et textes dans un module commun Android + web (Compose Multiplatform). Aucun changement visible dans l'appli.

### Ajouté

- Saisie de fin de manche : ce qui est tapé (points, Papayoo, Payoo 1, mode Détail) est enregistré au fur et à mesure. On le retrouve en revenant sur l'écran, après la fermeture de l'appli ou le rechargement de la page. La saisie est effacée quand la manche est validée. Une correction non validée n'est pas gardée, et les sauvegardes exportées ne contiennent pas cette saisie.
- Fin de manche : le dernier score manquant est proposé par soustraction, en gris dans sa case ; un appui le valide.
- Version web : si la base de données ne s'ouvre pas, un message clair avec un bouton « Réessayer » remplace l'appli, qui paraissait vide et n'enregistrait rien.
- Sauvegarde et version web complète (lot 3) :
  - sauvegarde complète à chaque fin de partie : automatique (appli Android, Chrome, Edge) dans un fichier choisi à la première fin de partie et modifiable dans le menu ⋮, ou proposée à chaque fois (Safari, Firefox, case « Ne plus proposer ») ; le rappel de 30 jours disparaît tant que la sauvegarde automatique est active ;
  - export, partage et import dans la version web ;
  - proposition de restaurer une sauvegarde quand l'appli est vide (« Commencer sans » : plus de proposition) ;
  - version web hors ligne (tout est mis en cache, icônes comprises), installable sur l'écran d'accueil (menu ⋮ → « Installer l'appli » ou instructions pour iPhone), bandeau « Nouvelle version disponible » ; demande de protection des données au navigateur, avec un message « Pensez à sauvegarder régulièrement » s'il refuse ;
  - « À propos » (version, licences) dans le menu ⋮.
  - Schéma de base version 6.
- Version web (lot 2) : module `web` (navigateur, WebAssembly) avec la même interface ; base SQLite dans le navigateur (Room 3, Web Worker SQLite WASM, stockage OPFS) ; boutons Précédent/Suivant et adresse (`#partie/12`) reliés à la navigation ; contenu centré et limité en largeur sur grand écran ; police de symboles pour ♠ ♥ ♦ ♣ et les flèches. Build web dans la CI, téléchargeable en artefact.
- Icônes des joueurs (Fluent Emoji : animaux, plantes, objets) : tirée au hasard à la création (sans doublon tant qu'il en reste), modifiable dans l'onglet Joueurs, les statistiques et la fenêtre « Nouveau joueur » ; sélecteur à onglets avec recherche. Schéma de base version 5 ; l'icône est dans les sauvegardes.
- Graphe de progression : échelle sur le plus haut score atteint (+10 %), bouton « Voir la cible » (masqué à partir de 80 % de la cible).
- Modifier une partie en cours (bouton ✎) : cible, variantes et cible (même pendant une manche commencée, sans effacer son début), joueurs (arrivée avec un score proposé à la moyenne, départ, retour, ordre), donneur et sens ; à partir de la prochaine manche, chaque manche garde ses règles ; trace dans le tableau des manches. Schéma de base version 4 et format de sauvegarde version 2 (les sauvegardes version 1 restent importables).
- Mise en ligne de la version web sur Cloudflare Pages : production à chaque version publiée, version de test à chaque push sur `main`, aperçu par PR.
- Sauvegardes : les anciennes sauvegardes restent importables après une évolution du format (fichier de référence par version, vérifié par un test).
- Sauvegarde : export JSON dans un dossier ou par partage, import avec fusion ou remplacement, rappel sur l'accueil (30 jours, report d'une semaine) ; menu ⋮ de l'accueil (thème, sauvegarde).
- La partie en cours de l'accueil et des statistiques est celle utilisée en dernier (schéma de base version 3, migration automatique).
- Barre de navigation : Accueil, Historique, Joueurs.
- Historique : recherche (joueur, date), filtre, reprise avec choix de la nouvelle cible, duplication, suppression avec confirmation.
- Statistiques d'un joueur (partie en cours ou toutes les parties) : moyenne, médiane, écart type, meilleure et pire manche, Papayoo, paris, Grand Chelem, manches à 0, répartition, dernières places ; ouvertes depuis l'onglet Joueurs ou le classement d'une partie.
- Correction des paris d'une manche enregistrée (ajout, modification, retrait).
- `docs/REGLES.md` : référence vivante des règles fonctionnelles.
- Écran de la partie : classement, graphe de progression avec détail d'un joueur, tableau des manches (correction), suppression de la dernière manche, fin anticipée.
- Écran de début de manche : donneur, écart (qui donne à qui), couleur du Papayoo avec dé virtuel, paris ; enregistrés aussitôt.
- Écran de fin de manche : saisie rapide ou détaillée, résultat de chaque joueur, correction d'une manche.
- Premier donneur choisi à la création et sens de rotation (horaire par défaut).
- Choix du thème (comme le téléphone, clair, sombre) sur l'accueil.
- Schéma de base version 2 (migration automatique testée).

- Écran d'accueil : partie en cours avec son classement, nouvelle partie, dernières parties terminées.
- Écran « Nouvelle partie » : joueurs connus proposés, nouveau joueur, placement autour de la table par glisser-déposer (actions TalkBack « Monter » / « Descendre »), répartition des cartes, score cible (valeurs courantes ou libre), variantes avec interrupteur général et aperçu du cycle d'écart.
- Couleurs dynamiques (clair / sombre selon le téléphone), polices Space Grotesk et Inter.
- Tests d'écran Roborazzi et workflow d'enregistrement des références.

- Base de données Room (joueurs, parties, places, manches, scores, derniers réglages de variantes) et dépôts `PlayerRepository` et `GameRepository` : création, manches, correction, fin anticipée, reprise avec cible relevée, duplication.
- Règles de fin et de reprise de partie dans le domaine (`GameLifecycle`), choix de variantes mémorisé (`VariantChoice`).
- Option « manche sans écart » pour la rotation gauche ↔ droite.
- Fusion automatique des PR de Dependabot quand la CI est verte.
- Tests instrumentés (Room) lancés sur émulateur Android 12 dans la CI ; tests unitaires des conversions base ↔ domaine.

### Modifié

- Identifiant de l'application : `com.leclaude.papayooreloaded`.
- Outils : Android Gradle Plugin 9.5, Gradle 9.9, Kotlin 2.5, compilation contre l'API 37.1, ktlint 2.0 fixé.
- Dépendances mises à jour (Dependabot).
- `AGENTS.md` renvoie vers les règles communes des projets Apps-505 (`RULES.md` du repo `standards`).
- `kotlinx-browser` 0.6.1 (version web) ; fuseau horaire lu par `TimeZoneContext.System.currentTimeZone()`, l'ancienne fonction de kotlinx-datetime étant obsolète.

### Première étape (2026-12-20, jamais publiée)

- Module `domain` en Kotlin pur : distribution, rotation de l'écart, saisie rapide et détaillée, score d'une manche avec les variantes (Grand Chelem, Payoo 1 bonus, Pari, Score exact), déroulement d'une partie (cible relevée, manches héritées), classement avec ex æquo, statistiques par joueur.
- Tests unitaires du moteur de règles et couverture Kover (90 % minimum).
- CI GitHub Actions : ktlint, detekt, build debug et release, tests, couverture, lint Android. Workflow de Release sur étiquette.
- Dependabot, modèles d'issues et de pull request.
- Documentation : README, architecture, ADR, guide d'utilisation.

[Non publié]: https://github.com/Apps-505/papayo-reloaded/compare/v0.1.0...HEAD
[0.1.0]: https://github.com/Apps-505/papayo-reloaded/releases/tag/v0.1.0
