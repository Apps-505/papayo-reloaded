# Règles de travail des agents (Claude et autres assistants de code)

## Règles communes : à lire en premier

Avant tout travail, lire les règles communes des projets Apps-505 : le sommaire [`RULES.md`](https://github.com/Apps-505/standards/blob/main/RULES.md) ([texte brut](https://raw.githubusercontent.com/Apps-505/standards/main/RULES.md)), puis les fichiers de `regles/` qu'il indique selon le travail. Elles s'appliquent ici : façon de travailler avec le propriétaire, PR et fusion automatique, tests, données, documentation, pièges connus.

- Dans Claude Code, le hook de démarrage `.claude/hooks/regles-communes.sh` charge `RULES.md` et `regles/travail.md` dans le contexte à chaque session, copie les autres fichiers en local, et avertit s'ils sont inaccessibles. `.claude/hooks/rappel-regles.sh` suspend une fois l'action qui relève de l'un d'eux et en donne le texte : l'appliquer, puis relancer l'action.
- Dans une session cloud, le hook `.claude/hooks/maven-central.sh` fait passer Gradle par un miroir de Maven Central (`regles/ci.md` § 9). S'il n'a pas tourné, le lancer avant de compiler.
- **Si `RULES.md` est inaccessible**, commencer la réponse par un avertissement au propriétaire (« ⚠️ Règles communes inaccessibles : … ») et ne pas deviner leur contenu.
- Ce fichier ne contient que ce qui est propre à papayo-reloaded. Si une règle d'ici contredit une règle commune, le signaler et demander au propriétaire laquelle suivre.

## Propre à papayo-reloaded

### Règles du jeu

- Règles du jeu : [docs/REGLES.md](docs/REGLES.md), qui fait foi (règles communes, § 11).
- Les règles du jeu restent dans le module `domain` (Kotlin pur, fonctions pures, testées) ; les écrans n'en contiennent pas.
- Couverture Kover de `domain` : au moins 90 % des lignes et 90 % des branches (la CI échoue en dessous).

### Android et web

- L'appli existe en version Android et en version web (Kotlin Multiplatform, `wasmJs`, Cloudflare Pages) : tenir compte des deux.
- Test de fumée (Playwright) pour la version web.
- **Essais sur téléphones simulés** (`phones.yml`, ADR 0024, 0027 et 0030) : l'agent les lance lui-même (*Run workflow*) et attend leur réussite :
  - avant de fusionner une PR qui touche la base, les sauvegardes, la version web (code qui lui est propre : `web/`, `wasmJsMain`) ou une dépendance en version majeure : lancer sur la branche de la PR, puis activer la fusion automatique une fois l'essai réussi ;
  - avant chaque publication : lancer sur `main` avec la case « Avant publication » (`-F inputs[safari]=true`), qui ajoute l'iPhone et Safari sur Mac, et rappeler au propriétaire l'essai sur un vrai iPhone (`README.md`) ;
  - « Safari sur Mac » annulé faute de machine : relancer une fois, puis continuer et le signaler au propriétaire. Essai en échec : corriger d'abord ;
  - avertissement « panne du simulateur, partie rejouée » : lire l'échec du premier essai avant de publier, et le signaler au propriétaire.
- Checks exigés sur `main` : `build`, `instrumented` (Android CI), `web` (Web, [ADR 0031](docs/adr/0031-test-web-separe.md)), `PR / Titre de la PR`.

### Données

- Sauvegardes : une sauvegarde faite par une version publiée doit **toujours** rester importable (fichiers de référence dans `app/src/test/resources/backups/`, ADR 0010).

### Procédures

- Procédures à suivre quand une demande s'en approche (`regles/travail.md`, § 1) : `.claude/skills/`, copiées du repo standards : ne pas les modifier ici.
- Nouvelles captures de référence, nouveau schéma Room ou nouveau verrou npm : procédure `captures-reference`.

### Où trouver quoi

- Présentation, commandes et conventions : [README.md](README.md).
- Architecture : [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md).
- Décisions techniques : [docs/adr/](docs/adr/README.md).
- Guide utilisateur : [docs/GUIDE.md](docs/GUIDE.md).
