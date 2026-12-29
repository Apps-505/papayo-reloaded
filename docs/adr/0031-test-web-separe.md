# 0031. Test du site séparé de sa mise en ligne

- Statut : Acceptée (remplace, dans l'ADR [0016](0016-protection-de-main-et-fusion.md), le contrôle exigé `deploy` par `web`)
- Date : 2026-12-29

## Contexte

Le job `deploy` de `web.yml` construisait le site, le testait dans Chrome, puis le mettait en ligne. Comme il est exigé avant une fusion, une panne de Cloudflare bloquait toutes les PR, même quand le site fonctionnait.

## Décision

Accord du propriétaire (2026-12-29), comme dans tableur-plus :

- `web` construit et teste le site ; `deploy` met en ligne ce même site, seulement s'il est testé.
- Contrôle à exiger sur `main` : `web`, à la place de `deploy`.
- Tant que `deploy` est encore exigé, il échoue si `web` a échoué : sauté, il compterait comme réussi.

## Conséquences

- Panne de Cloudflare : les fusions continuent ; relancer seulement `deploy` ensuite.
- Le ruleset est modifié à la main par le propriétaire.
