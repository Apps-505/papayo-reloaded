# 0023. Tri des vérifications de la CI partagé entre les applis

- Statut : Acceptée
- Date : 2026-12-24

## Contexte

Complète l'ADR 0022, dont les règles restent valables. click2play adopte la même CI allégée ; copier les scripts `portee-ci.sh` et `portee-ci-test.sh` dans chaque appli irait contre la règle commune : une étape de CI commune va dans une action partagée du repo Apps-505/standards.

## Décision

- Les deux scripts sont remplacés par l'action partagée `portee-ci`.
- Ce qui est propre à l'appli (chemins sans effet sur la base, autre documentation, exemples vérifiés à chaque passage) est dans `.github/portee-ci.txt`.
- Les fichiers communs copiés de `standards` lancent `build`, qui les compare à leur référence, sans l'émulateur. Leur liste vient de `standards`.

## Conséquences

- Classement inchangé : l'ancien script et l'action ont donné le même résultat sur 170 fichiers du dépôt.
- Une correction du tri profite aux deux applis, sans PR dans chacune.
