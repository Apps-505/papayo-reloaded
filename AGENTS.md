# Règles de travail des agents (Claude et autres assistants de code)

Ce dépôt est développé par des agents, à la demande du propriétaire, qui ne modifie pas le code lui-même.
Ces règles s'appliquent à toute évolution, petite ou grande.

## Règles communes : à lire en premier

Avant tout travail, lire les règles communes des projets Apps-505, en particulier la section 1 (« Façon de travailler avec les agents ») : [`RULES.md`](https://github.com/Apps-505/standards/blob/main/RULES.md) ([texte brut](https://raw.githubusercontent.com/Apps-505/standards/main/RULES.md)).

- Les sections ci-dessous précisent ces règles pour ce projet.
- Si une règle d'ici contredit une règle commune, le signaler et demander au propriétaire laquelle suivre.
- Si `RULES.md` est inaccessible, le dire au propriétaire au lieu de deviner son contenu.

## 1. Ne rien déduire : lever les ambiguïtés avant d'implémenter

- Avant d'écrire du code, **relire la demande et lister ses ambiguïtés** : tout ce qui peut se comprendre de deux façons, et tout cas limite que la demande ne règle pas (valeurs par défaut, arrondis, cas vides, interaction avec les fonctions existantes, données déjà enregistrées, versions web et Android…).
- **Poser ces questions au propriétaire avant l'implémentation**, avec des options claires et, si utile, une option recommandée. Ne pas choisir à sa place une règle fonctionnelle, même « évidente ».
- Si un point n'apparaît qu'en cours de route, s'arrêter et le demander. Si une décision a malgré tout dû être prise (choix purement technique, invisible pour l'utilisateur), **la signaler explicitement** dans le compte rendu pour validation.
- Une réponse du propriétaire qui précise ou corrige une règle est reportée aussitôt dans `docs/REGLES.md`.

## 2. Bonnes pratiques

- Suivre les bonnes pratiques du domaine (Kotlin, Android, Compose Multiplatform, web) et **proposer** celles qui pourraient être utiles, sans les imposer.
- Les règles du jeu restent dans le module `domain` (fonctions pures, testées) ; les écrans n'en contiennent pas.
- Tests : unitaires pour toute règle nouvelle ou modifiée ; captures Roborazzi pour tout écran nouveau ou modifié ; tests instrumentés pour la base ; test de fumée pour la version web.
- La CI (`Android CI`, `Web`) doit être verte avant de considérer une évolution terminée.

## 3. Git et pull requests

- `main` est protégée : toute modification passe par une PR dont la CI est verte, fusionnée en squash (ADR 0016).
- **Fusion automatique** : l'agent active la fusion automatique de GitHub sur sa PR dès son ouverture, ou la fusionne lui-même si elle est déjà verte. CI rouge : il la corrige, sans contourner le ruleset. Il gère l'ordre des PR dépendantes (ADR 0019, `RULES.md` § 1).
- Titre de PR et messages de commit au format Conventional Commits, description en français : `type(portée)!: description`, types `feat`, `fix`, `docs`, `refactor`, `test`, `ci`, `build`, `chore`. Le titre de la PR devient le message du commit sur `main`.

## 4. Documentation tenue à jour, dans le même commit que le code

- `docs/REGLES.md` : règles fonctionnelles (référence ; en cas d'écart avec le code, ce fichier fait foi).
- `docs/adr/` : décisions techniques (nouvel ADR pour toute décision structurante).
- `docs/ARCHITECTURE.md`, `README.md`, `CHANGELOG.md`, `docs/GUIDE.md`.
- Documentation, commentaires et textes de l'appli : en français (textes anglais aussi dans `values/strings.xml`).

## 5. Compatibilité des données

- Schéma de base : toute modification incrémente la version, avec une migration testée ; un schéma publié ne change jamais.
- Sauvegardes : une sauvegarde faite par une version publiée doit **toujours** rester importable (fichiers de référence dans `app/src/test/resources/backups/`, voir ADR 0010).

## 6. Procédures

- Nouvelles captures de référence, nouveau schéma Room ou nouveau verrou npm : workflow « Screenshot references » (onglet Actions), puis **vérifier chaque image modifiée** avant de considérer le travail terminé.
- Jamais de secret dans le dépôt ni dans les échanges : les clés vont dans les secrets GitHub.
