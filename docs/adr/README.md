# Décisions d'architecture (ADR)

Chaque décision structurante est notée dans un fichier numéroté : contexte, décision, conséquences. Une décision remplacée n'est pas effacée : on ajoute un nouvel ADR qui la remplace.

| N° | Décision | Statut |
|---|---|---|
| [0001](0001-android-natif.md) | Android natif, Kotlin et Compose | Acceptée |
| [0002](0002-module-domain-kotlin-pur.md) | Règles du jeu dans un module Kotlin pur | Acceptée |
| [0003](0003-regles-du-jeu.md) | Règles du jeu et variantes retenues | Acceptée |
| [0004](0004-room-2-8.md) | Base de données : Room 2.8 | Remplacée par 0011 (Room 3) |
| [0005](0005-interface.md) | Interface : thème, polices, navigation, tests d'écran | Acceptée (couleurs remplacées par 0025) |
| [0006](0006-injection-hilt.md) | Injection de dépendances : Hilt | Remplacée par 0011 (Koin) |
| [0007](0007-qualite-et-tests.md) | Qualité du code et stratégie de tests | Acceptée (étapes lancées sur une PR précisées par 0022) |
| [0008](0008-dependances-et-publication.md) | Dépendances, versions et publication | Acceptée (signature des versions de test remplacée par 0015, Dependabot par 0017, numérotation complétée par 0018, publication remplacée par 0020) |
| [0009](0009-saisie-en-cours-en-base.md) | Début de manche enregistré en base | Acceptée (fin de manche en mémoire remplacée par 0026) |
| [0010](0010-sauvegarde-json.md) | Sauvegarde : export et import JSON | Acceptée |
| [0011](0011-kotlin-multiplatform.md) | Kotlin Multiplatform pour une version web | Acceptée |
| [0012](0012-modifier-une-partie.md) | Modifier les paramètres d'une partie en cours | Acceptée |
| [0013](0013-icones-des-joueurs.md) | Icônes des joueurs | Acceptée |
| [0014](0014-sauvegarde-fin-de-partie-et-pwa.md) | Sauvegarde de fin de partie, version hors ligne et installable | Acceptée |
| [0015](0015-cle-de-test-dans-les-secrets.md) | Clé de signature de test rangée dans les Secrets GitHub | Acceptée |
| [0016](0016-protection-de-main-et-fusion.md) | Protection de `main`, fusion en squash et titre des PR | Acceptée (fusion par le propriétaire et étiquette `v1` remplacées par 0019, types de commit complétés par 0021) |
| [0017](0017-dependabot-fusion-automatique.md) | Dependabot : PR groupées et fusion automatique des mineures | Acceptée |
| [0018](0018-numero-de-version.md) | Numéro de version calculé par la CI | Acceptée (complétée par 0020) |
| [0019](0019-fusion-automatique-des-pr-des-agents.md) | Fusion automatique des PR des agents | Acceptée |
| [0020](0020-publication-par-une-release-github.md) | Publication par une Release GitHub | Acceptée |
| [0021](0021-types-de-commit-style-et-perf.md) | Types de commit `style` et `perf` | Acceptée |
| [0022](0022-ci-allegee-sur-les-pr.md) | CI allégée sur les PR | Acceptée (complétée par 0023) |
| [0023](0023-tri-de-la-ci-partage.md) | Tri des vérifications de la CI partagé entre les applis | Acceptée |
| [0024](0024-essais-sur-telephones-simules.md) | Essais sur téléphones simulés | Acceptée |
| [0025](0025-design-commun.md) | Design commun aux applis d'Apps-505 | Acceptée |
| [0026](0026-saisie-de-fin-de-manche-en-base.md) | Saisie de fin de manche enregistrée en base | Acceptée |
| [0027](0027-essais-iphone-plus-courts.md) | Essais sur iPhone simulé moins fréquents et plus courts | Acceptée |
| [0028](0028-essai-safari-sur-mac.md) | Essai dans Safari sur Mac | Remplacée par 0030 |
| [0029](0029-boutons-communs.md) | Boutons communs à tous les écrans | Acceptée |
| [0030](0030-test-safari-minimal.md) | Test Safari minimal | Acceptée |
| [0031](0031-test-web-separe.md) | Test du site séparé de sa mise en ligne | Acceptée |

Modèle d'une nouvelle fiche : [template.md](template.md).
