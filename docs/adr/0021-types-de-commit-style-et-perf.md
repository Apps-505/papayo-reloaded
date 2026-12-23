# 0021. Types de commit `style` et `perf`

- Statut : Acceptée
- Date : 2026-12-23

## Contexte

Complète l'ADR 0016, qui autorise huit types dans les titres de PR. Les règles communes (`RULES.md` du repo `standards`, § 2) et le workflow partagé `titre-pr.yml` en acceptent dix : `style` et `perf` y ont été ajoutés. Les documents de ce repo n'en citaient toujours que huit.

## Décision

Les types autorisés sont ceux des règles communes : `feat`, `fix`, `docs`, `style` (mise en forme du code), `refactor`, `perf` (performances), `test`, `ci`, `build`, `chore`. Le reste de l'ADR 0016 est inchangé.

## Conséquences

- Le README et le modèle de PR citent les dix types.
- Aucun changement dans la CI : le contrôle du titre les acceptait déjà.
