# 0017. Dependabot : PR groupées et fusion automatique des mineures

- Statut : Acceptée
- Date : 2026-12-22

## Contexte

Remplace le point « Dependabot » de l'ADR 0008. Dependabot ouvrait plusieurs PR par semaine (groupes AndroidX et Kotlin, puis une PR par autre dépendance), et `dependabot-automerge.yml` fusionnait chacune dès que la CI Android était verte, versions majeures comprises. Les mises à jour Gradle dépendent les unes des autres (Kotlin, AGP, KSP, Compose) : fusionnées séparément, elles échouent. Une fusion faite par le jeton intégré de GitHub ne déclenche pas les workflows : après une fusion automatique, ni la CI ni la mise en ligne de test ne tournaient sur `main`. Règles communes : `RULES.md` du repo `standards`, § 9.

## Décision

- **Une PR par écosystème et par dossier** : toutes les dépendances Gradle, toutes les actions GitHub, `web/worker` (npm), `web/smoke` (npm). Les majeures ne sont pas séparées.
- Titres des PR de Dependabot au format Conventional Commits : `build(deps): …` (Gradle, npm), `ci(deps): …` (actions GitHub).
- **Fusion automatique** (`dependabot-automerge.yml`) : à l'ouverture ou à la mise à jour de la PR, si elle ne contient que des versions mineures ou des correctifs, la fusion automatique native de GitHub est activée (squash). GitHub fusionne quand tous les checks exigés par le ruleset de `main` (ADR 0016) sont verts.
  - Une PR qui contient **au moins une** version majeure attend le propriétaire, en entier.
  - En `0.x`, un changement du deuxième nombre (0.5 → 0.6) compte comme une majeure.
  - Une version illisible (sans numéro) est traitée comme une majeure.
- **CI relancée après la fusion** (`dependabot-apres-fusion.yml`) : à la fin du dernier check d'une PR de Dependabot fusionnée, la CI Android et la mise en ligne de test web sont relancées sur `main` par `workflow_dispatch`, que le jeton intégré a le droit de déclencher. Pas de jeton personnel ni de GitHub App à gérer.

## Conséquences

- Une PR Gradle par semaine au plus ; une CI rouge (ou une majeure) bloque toutes les mises à jour Gradle de la semaine, et la PR sert de point de départ aux corrections.
- La fusion automatique exige le réglage « Allow auto-merge » et le ruleset de `main` : sans checks exigés, GitHub fusionnerait tout de suite.
- Les runs de `main` relancés apparaissent comme « workflow_dispatch » dans l'onglet Actions.
- Alternative écartée : un jeton personnel ou une GitHub App rangés dans les secrets, pour que la fusion déclenche elle-même les workflows. Plus simple dans le code, mais un secret à créer, renouveler et protéger.
