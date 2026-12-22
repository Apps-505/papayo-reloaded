# 0019. Fusion automatique des PR des agents

- Statut : Acceptée
- Date : 2026-12-22

## Contexte

Complète l'ADR 0016, qui prévoyait que le propriétaire fusionne lui-même chaque PR et que le workflow partagé de vérification du titre soit appelé à l'étiquette `v1` du repo `standards`. Le propriétaire suit le projet depuis son téléphone et ne souhaite pas fusionner les PR à la main. Les agents ne peuvent pas déplacer une étiquette : chaque évolution du workflow partagé demandait une action manuelle. Règles communes : `RULES.md` du repo `standards`, § 1 et § 8.

## Décision

- **Fusion automatique des PR des agents** : l'agent active la fusion automatique de GitHub (squash) dès l'ouverture de sa PR. GitHub fusionne quand tous les checks exigés par le ruleset de `main` sont verts. Si la PR est déjà verte (GitHub refuse alors la fusion automatique), l'agent la fusionne lui-même, en squash.
  - CI rouge : la PR reste ouverte et l'agent la corrige ; il ne contourne jamais le ruleset.
  - L'agent gère l'ordre des PR qui dépendent les unes des autres.
  - Le propriétaire peut désactiver la fusion automatique d'une PR pour la relire avant.
  - Restent au propriétaire : les PR de Dependabot avec une version majeure (ADR 0017), les réglages du repo, les étiquettes et les secrets.
- **Workflow partagé appelé sur `main`** du repo `standards` (`@main`) au lieu de l'étiquette `v1`.

## Conséquences

- La CI verte devient la seule barrière avant `main` : les checks exigés (ADR 0016) doivent couvrir tout ce qui compte.
- Une modification du workflow partagé, une fois fusionnée dans `standards`, s'applique aussitôt à ce repo ; elle doit rester compatible avec les appels existants.
