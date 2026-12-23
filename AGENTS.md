# Règles de travail des agents (Claude et autres assistants de code)

## Règles communes : à lire en premier

Avant tout travail, lire les règles communes des projets Apps-505 : le sommaire [`RULES.md`](https://github.com/Apps-505/standards/blob/main/RULES.md) ([texte brut](https://raw.githubusercontent.com/Apps-505/standards/main/RULES.md)), puis les fichiers de `regles/` qu'il indique selon le travail. Elles s'appliquent ici : façon de travailler avec le propriétaire, PR et fusion automatique, tests, données, documentation, pièges connus.

- Dans Claude Code, le hook de démarrage `.claude/hooks/regles-communes.sh` charge `RULES.md` et `regles/travail.md` dans le contexte à chaque session, copie les autres fichiers en local, et avertit s'ils sont inaccessibles.
- **Si `RULES.md` est inaccessible**, commencer la réponse par un avertissement au propriétaire (« ⚠️ Règles communes inaccessibles : … ») et ne pas deviner leur contenu.
- Ce fichier ne contient que ce qui est propre à papayo-reloaded. Si une règle d'ici contredit une règle commune, le signaler et demander au propriétaire laquelle suivre.

## Propre à papayo-reloaded

### Règles du jeu

- `docs/REGLES.md` fait foi pour les règles fonctionnelles : en cas d'écart avec le code, c'est le code qui est faux. Une réponse du propriétaire qui précise ou corrige une règle y est reportée aussitôt.
- Les règles du jeu restent dans le module `domain` (Kotlin pur, fonctions pures, testées) ; les écrans n'en contiennent pas.
- Couverture Kover de `domain` : au moins 90 % (la CI échoue en dessous).

### Android et web

- L'appli existe en version Android et en version web (Kotlin Multiplatform, `wasmJs`, Cloudflare Pages) : tenir compte des deux.
- Test de fumée (Playwright) pour la version web.
- Textes de l'appli en français (`values-fr/`) et en anglais (`values/`).
- Checks exigés sur `main` : `build`, `instrumented` (Android CI), `deploy` (Web), `PR / Titre de la PR`.

### Données

- Sauvegardes : une sauvegarde faite par une version publiée doit **toujours** rester importable (fichiers de référence dans `app/src/test/resources/backups/`, ADR 0010).

### Procédures

- Nouvelles captures de référence, nouveau schéma Room ou nouveau verrou npm : workflow « Captures de référence » (onglet Actions) sur la branche de la PR, puis **vérifier chaque image modifiée** (commentaire avant/après dans la PR) et pousser un commit (`git commit --allow-empty` au besoin) : il lance la CI et débloque la PR.

### Où trouver quoi

- Présentation, commandes et conventions : [README.md](README.md).
- Architecture : [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md).
- Décisions techniques : [docs/adr/](docs/adr/README.md).
- Guide utilisateur : [docs/GUIDE.md](docs/GUIDE.md).
