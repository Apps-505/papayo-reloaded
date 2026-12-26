# 0028. Essai dans Safari sur Mac

- Statut : Acceptée (complète les ADR [0024](0024-essais-sur-telephones-simules.md) et [0027](0027-essais-iphone-plus-courts.md))
- Date : 2026-12-26

## Contexte

Dans Safari 27.2, la version web ne dessinait rien et plantait à « Nouveau joueur ». Les essais étaient verts : l'iPhone simulé des machines de GitHub a Safari 26.2, plus ancien. Le Safari de leurs Mac est, lui, à jour.

## Décision

Accord du propriétaire (2026-12-26) :

- **Un essai de plus dans `phones.yml`** : la même partie complète dans Safari sur Mac (job « Safari sur Mac », `web/smoke/phones/mac.mjs`), fenêtre étroite et souris. Case « Essai dans Safari sur Mac ».
- **Quand** : comme l'iPhone, qu'il complète sans le remplacer.
- **Contrôle de l'image** : à chaque capture, l'essai lit les points dessinés par l'appli et échoue si l'écran est vide. Le scénario seul ne suffit pas : il lit l'arbre d'accessibilité, présent même quand rien n'est dessiné.
- **Pas bloquant sans machine** : si GitHub n'attribue aucun Mac, l'agent relance une fois, puis continue et le signale. Un échec de la partie, lui, bloque.

## Conséquences

- Environ une minute de partie, sans simulateur à démarrer.
- Machine `macos-26` : sur les Mac Intel, l'affichage de Safari est coupé en boucle.
- La capture d'écran du Mac ne montre pas l'appli (dessin WebGL absent de l'écran virtuel). Pour lire l'image, l'essai demande au navigateur de garder le dessin (`preserveDrawingBuffer`), ce que le site publié ne fait pas.
- Non couvert : le toucher, le clavier de l'iPhone et l'installation sur l'écran d'accueil.
